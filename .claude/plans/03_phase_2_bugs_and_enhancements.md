# RepVault — Phase 2 Bug Fixes & Enhancements

## Context

RepVault (Android/Kotlin/Jetpack Compose, `com.shadowhokageforge.repvault`) has shipped its
prototype-faithful build plus a first enhancement round (exercise library, profile/weight tracking,
background rest timer, PREVIOUS column, per-exercise stats — `.claude/plans/02_phase_1_enhancements.md`,
merged as `6a52088`). This round is a mixed bug-fix/polish pass surfaced from using the app: one stale
UI value, one UX gap in workout naming, a missing timer control, a missing gesture, one silent audio bug,
one stale-state bug, one race condition, one overlay-positioning bug, and one gesture-confirmation bug.

Three of these are not "add a feature" work — they're root-cause bugs with a specific mechanism:
- **Rest timer silent** (item 5): `MediaPlayer.create()` prepares the player *before* `setAudioAttributes()`
  is applied, so the ALARM-stream binding never reliably takes effect — vibration works because
  `Vibrator` doesn't go through any audio stream at all.
- **Active-session reset** (item 8): the existing guard in `WorkoutViewModel` (`if (session.value != null)
  return`) is real and correct, but `ActiveWorkoutStore`'s persisted-session restore on cold start is
  *asynchronous* — a fast tap on "Start Empty Workout"/"Start Routine" right after launch can race past
  the guard before restoration lands, overwriting the not-yet-restored session.
- **Rep-range header** (item 6): `ExerciseSetTable.kt` computes its header schema with a hardcoded
  `repRangeEnabled = false`, ignoring the real parameter that's correctly threaded through everywhere
  else in the same file; separately, the label "REP RANGE" doesn't exist anywhere in the codebase yet.

Everything below was confirmed by direct reads of the current source (not inferred), with exact
file:line references. Follow the shared architecture patterns already established: manual DI via
`AppContainer`, StateFlow via `combine(...).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),
initial)`, `RepVaultTheme` tokens only (no raw hex/stock Material), `appViewModel { it.xViewModel() }` +
`fun AppContainer.xViewModel()` factory pattern for any new ViewModel.

---

## 1. History tab shows hardcoded "AP" initials

`ui/history/HistoryScreen.kt:57` — `InitialsAvatar(initials = "AP", size = 38.dp)`, a literal. There's
already a real `ProfileRepository` (used correctly by `ui/profile/ProfileViewModel.kt`) computing
initials via `profile?.name?.let { PickerInitials.of(it) }.orEmpty()` (`domain/calc/PickerInitials.kt`).
`HistoryViewModel`'s constructor currently only takes `workoutRepository, preferencesRepository`.

- Add `initials: String = ""` to `HistoryUiState` (`ui/history/HistoryViewModel.kt`).
- Add `profileRepository: ProfileRepository` param to `HistoryViewModel`, include `profileRepository.observe()`
  in the existing `combine(...)` (currently 2-flow, becomes 3-flow — typed overload, no vararg needed),
  compute `initials` the same way `ProfileViewModel` does.
- Update `AppContainer.historyViewModel()` factory to pass `profileRepository` (already exposed on
  `AppContainer`).
- `HistoryScreen.kt:57` → `InitialsAvatar(initials = state.initials, size = 38.dp)`.

Trivial, isolated. **Sequencing note:** item 9 also edits `HistoryScreen.kt` (the `HistoryCard`'s
overflow trigger) — do this item first to avoid overlapping diffs.

## 2. Default workout name based on time of day

`session/ActiveWorkoutStore.kt:75` — `fun startEmpty() = start(title = "Quick Workout", ...)`, hardcoded.
The store already has `timeSource: TimeSource` injected (`core/time/TimeSource.kt`) and uses
`timeSource.nowEpochMillis()` elsewhere in the same file.

- New file `domain/calc/TimeOfDayLabel.kt`:
  ```kotlin
  object TimeOfDayLabel {
      fun of(hourOfDay: Int): String = when (hourOfDay) {
          in 5..11 -> "Morning Workout"
          in 12..16 -> "Afternoon Workout"
          in 17..20 -> "Evening Workout"
          else -> "Night Workout" // 21-23, 0-4
      }
  }
  ```
- `ActiveWorkoutStore.startEmpty()` converts `timeSource.nowEpochMillis()` to local hour via
  `Instant.ofEpochMilli(...).atZone(ZoneId.systemDefault()).hour` (same pattern as
  `ProfileViewModel`'s `sinceFormatter`) and passes it to `TimeOfDayLabel.of(hour)` as the title.
- New unit test `TimeOfDayLabelTest.kt` (boundary values at 4/5/11/12/16/17/20/21), sibling to the
  existing `PickerInitialsTest.kt` pattern.

Trivial, fully independent, pure function so no TimeSource mocking needed for the boundary logic itself.

## 3. Add, edit, and pause the active workout timer

`ActiveWorkoutStore.kt`'s `elapsedSeconds` is purely derived each tick from `startedAtEpochMillis` (never
accumulated — this is a deliberate architectural principle, documented in the class's own doc comment).
`ActiveWorkoutSnapshot` has no pause concept at all today. The header's `Text(state.timerLabel, ...)`
in `ActiveWorkoutScreen.kt` (~line 158) is currently non-interactive.

**`ActiveWorkoutSnapshot`** gains two additive fields (safe for `kotlinx.serialization` default-value
decode of already-persisted sessions):
```kotlin
val pausedAtEpochMillis: Long? = null,   // non-null while currently paused
val accumulatedPausedMillis: Long = 0,   // total time spent paused, across all past pause/resume cycles
```

**Updated `tick()`:**
```kotlin
private fun tick() {
    val session = _session.value ?: return
    val effectiveNow = session.pausedAtEpochMillis ?: timeSource.nowEpochMillis()
    val rawElapsedMillis = (effectiveNow - session.startedAtEpochMillis) - session.accumulatedPausedMillis
    _elapsedSeconds.value = (rawElapsedMillis / 1000).coerceAtLeast(0)
}
```
While paused, `effectiveNow` is pinned to `pausedAtEpochMillis`, so elapsed freezes. This keeps "derive,
don't accumulate" for the running portion; only the paused *duration* is summed, which is unavoidable
since it's inherently an interval sum.

**New store methods** (siblings to `start()`, not routed through the existing `mutate()` helper since
that operates on `exercises: List<WorkoutExercise>` only — these mutate top-level snapshot fields
directly via `_session.value = current.copy(...)` + `persist()`, matching `start()`'s own style):
```kotlin
fun pause()   // no-ops if already paused; sets pausedAtEpochMillis = now
fun resume()  // no-ops if not paused; folds (now - pausedAtEpochMillis) into accumulatedPausedMillis, clears pausedAtEpochMillis
fun setElapsedSeconds(newElapsedSeconds: Long)  // manual edit; recomputes startedAtEpochMillis so the derive-not-accumulate invariant holds afterward, resets accumulatedPausedMillis to 0, stays paused
```
Manual editing is restricted to while paused (pause first → edit → resume) — editing while running is
ambiguous (the typed value is stale by render time) and avoids a race with the 1s tick coroutine.

**Rest timer independence:** `RestTimerStore` (the between-sets countdown) is fully decoupled — its own
`endsAtEpochMillis`/`SystemTimeSource`. It should **not** pause when the main workout clock pauses; rest
between sets keeps elapsing regardless of whether the user paused their total-session clock.

**`ActiveWorkoutViewModel`:** add `isPaused: Boolean` to `ActiveWorkoutUiState` (derived from the
already-flowing `session.pausedAtEpochMillis != null`, no new flow needed), and `pauseTimer()`,
`resumeTimer()`, `setElapsedSeconds(Long)` methods mapping 1:1 to the store.

**UI (`ActiveWorkoutScreen.kt`):** make the header timer `Text` tappable (`Modifier.clickable`), opening
a new `EditTimerDialog` composable (new file `ui/active/EditTimerDialog.kt`) styled like the existing
`IncompleteSetsDialog` `AlertDialog` (`RepVaultTheme` container/title/text colors, `TextButton`
confirm/dismiss) with: a Pause/Resume toggle and an mm:ss (or hh:mm:ss) text field, enabled only while
paused. Add `Formatters.parseTimerLabel(text: String): Long?` to `core/format/Formatters.kt` as the
mirror of the existing `Formatters.timerLabel(Long): String`. While paused, dim the header timer color
(`colors.textMuted` instead of `colors.accent`) and show a small "Paused" label beneath it.

**Sequencing note:** items 3 and 8 both touch `ActiveWorkoutStore.kt` — do item 8 first (small,
isolated diff) then item 3, to keep each change reviewable independently.

## 4. Swipe to navigate between the 3 bottom tabs

`ui/root/RootScreen.kt` currently swaps tab content via a plain `when(selectedTab)` block — no Pager.
`HorizontalPager`/`rememberPagerState` (`androidx.compose.foundation.pager`) is already available
transitively (no new Gradle dependency). All three tab ViewModels (`HistoryViewModel`, `WorkoutViewModel`,
`ProfileViewModel`) are fully reactive (StateFlow via `combine` over repository `Flow`s, no one-shot
`LaunchedEffect(Unit)` loads) and share the `Root` NavHost destination's `ViewModelStoreOwner`, so
composing all three simultaneously as adjacent pager pages is safe (no stale-data/reload risk).

```kotlin
val pagerState = rememberPagerState(initialPage = selectedTab.ordinal, pageCount = { RootTab.entries.size })

LaunchedEffect(selectedTab) {
    if (pagerState.currentPage != selectedTab.ordinal) pagerState.animateScrollToPage(selectedTab.ordinal)
}
LaunchedEffect(pagerState) {
    snapshotFlow { pagerState.settledPage }.collect { page ->
        val tab = RootTab.entries[page]
        if (tab != selectedTab) onSelectedTabChange(tab)
    }
}

Box(modifier = Modifier.weight(1f)) {
    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
        when (RootTab.entries[page]) {
            RootTab.HISTORY -> HistoryRoute(...)
            RootTab.WORKOUT -> WorkoutRoute(...)
            RootTab.PROFILE -> ProfileRoute(...)
        }
    }
    ActiveSessionBannerRoute(onResume = onStartWorkout, modifier = Modifier.align(Alignment.BottomCenter))
}
```
Key points: use `snapshotFlow { pagerState.settledPage }` (not `currentPage`, which fires continuously
mid-drag) so `onSelectedTabChange` only fires once a swipe settles, avoiding redundant writes/jank.
`ActiveSessionBannerRoute` stays a `Box` sibling of the pager (unchanged from today's structure) so it
persists across swipes. `RootRoute`'s public signature (`selectedTab`, `onSelectedTabChange`, etc.) is
unchanged — no caller updates needed. `ActiveWorkout` is a separate sibling NavHost destination reached
via `navController.navigate(ActiveWorkout)`, entirely outside `RootRoute`'s composition — no
gesture-conflict handling needed.

**Risk:** the riskiest item alongside #10 — feedback-loop correctness between `pagerState` and the
hoisted `selectedTab` needs on-device testing (tap-nav mid-swipe, rapid double-tap).

## 5. Rest timer rings but doesn't play sound

`service/RestTimerService.kt`'s `ringAndVibrate()` calls `MediaPlayer.create(this, R.raw.timer_bell)`,
which internally calls `setDataSource()` + synchronous `prepare()` *before* returning — so the
`.apply { setAudioAttributes(...) }` afterward runs on an already-prepared player and doesn't reliably
rebind the ALARM stream. Vibration is unaffected since `Vibrator` never goes through an audio stream.

Fix: construct `MediaPlayer()` manually and set attributes **before** `setDataSource()`/`prepareAsync()`
(keeping `USAGE_ALARM` — a silent rest-timer chime defeats the purpose, and DND-bypass matters for gym use):
```kotlin
private fun ringAndVibrate() {
    runCatching {
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            resources.openRawResourceFd(R.raw.timer_bell).use {
                setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }
            setOnPreparedListener { it.start() }
            setOnCompletionListener { it.release() }
            setOnErrorListener { mp, _, _ -> mp.release(); true }
            prepareAsync()
        }
    }
    runCatching { /* existing vibrate code, unchanged */ }
}
```
`prepareAsync()` is asynchronous (replacing the previous synchronous `.create()`), so playback moves to
`setOnPreparedListener`. `setOnErrorListener` added so a mid-prepare failure releases the player instead
of leaking it — the previous `.create()`-returns-null failure mode is now either an exception (caught by
`runCatching`) or an async `onError` callback (now handled).

Fully self-contained (single file, single method), independent of every other item.

## 6. "REPS" header doesn't switch to "REP RANGE"

Two confirmed bugs, both real: (a) `ExerciseSetTable.kt:76` hardcodes `type.fieldSchema(unit,
repRangeEnabled = false)`, ignoring the real `repRangeEnabled` composable parameter that's correctly
threaded through for per-row placeholders elsewhere in the same file (line 139). (b)
`SetFieldSchema.kt`'s `fieldSchema()` always sets `labelB = "REPS"` — the literal "REP RANGE" doesn't
exist anywhere in the codebase. The toggle wiring itself (`RoutineDraftStore.toggleRepRange` →
`RoutineEditorViewModel` → `RoutineEditorScreen` → `ExerciseSetTable`) is confirmed correct — the bug is
purely in these two files, not stale state.

**`SetFieldSchema.kt`** — add a `labelB` override:
```kotlin
val labelApplies = repRangeEnabled && supportsRepRange()
val rangeApplies = labelApplies && repRangeMin.isNotBlank() && repRangeMax.isNotBlank()
return base.copy(
    labelB = if (labelApplies) "REP RANGE" else base.labelB,
    placeholderB = if (rangeApplies) "$repRangeMin-$repRangeMax" else base.placeholderB,
)
```
(`labelApplies` has no blank-check — the header should say "REP RANGE" as soon as the toggle is on,
independent of whether a specific set already has values filled in.)

**`ExerciseSetTable.kt:76`** — `type.fieldSchema(unit, repRangeEnabled = repRangeEnabled)` (pass the
real param instead of the literal `false`).

**Existing test** `app/src/test/.../domain/model/SetFieldSchemaTest.kt` — extend with cases asserting
`labelB == "REP RANGE"` when enabled for WEIGHTS/BODYWEIGHT, unchanged `"REPS"` when disabled, and
unaffected DURATION/DISTANCE/WEIGHT_DISTANCE types.

**Verify, don't necessarily fix:** the header's `"${schema.labelB} ▾"` (line 107) reads fine as
"REP RANGE ▾"; EDITOR mode's labelB column uses `Modifier.weight(1f)` (flexible, not fixed-width) so
the longer text should reflow without clipping — spot-check on a 360dp-wide device during verification.

Trivial-low risk, two isolated edits plus an existing test file to extend.

## 7. Keyboard covers the last exercise's inputs in Active Workout

`ActiveWorkoutScreen.kt`'s `LazyColumn` uses a static `bottom = 26.dp` in `contentPadding` that doesn't
grow with the IME. `AndroidManifest.xml` already has `android:windowSoftInputMode="adjustResize"` on
`MainActivity`, but that alone only resizes the window — it doesn't grow the LazyColumn's own bottom
inset. Zero usages of `imePadding()`/`WindowInsets.ime` anywhere in the app today (confirmed via
search) — this will be the first.

Fix: `Modifier.imePadding()` on the `LazyColumn` itself (not the outer `Column`, so the sticky header
Row stays pinned and unaffected):
```kotlin
LazyColumn(
    modifier = Modifier.fillMaxSize().imePadding(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 26.dp),
    ...
)
```
This is additive with `adjustResize` (not fighting it) and with the existing static `26.dp` bottom
padding — the resting visual spacing is preserved, and the dynamic IME inset is added only while the
keyboard is showing.

**Also check `RoutineEditorScreen.kt` and `EditWorkoutScreen.kt`** in the same work session — they very
likely have the identical `ExerciseSetTable`-in-`LazyColumn` shape and may share this bug; apply the
same one-line fix there if it reproduces.

Trivial, isolated, first usage of this pattern in the app.

## 8. Starting a new workout while one is active can reset it (race condition)

**Confirmed via direct read, not a missing guard:** `WorkoutViewModel.startEmpty()`/`startRoutine()`
already do `if (activeWorkoutStore.session.value != null) return` before calling through. The actual bug:
`ActiveWorkoutStore`'s `init` block restores any persisted session **asynchronously**
(`scope.launch { ... _session.value = it; restored = true; tick() }`), and the `restored` field is
private and never read anywhere. On cold start, tapping "Start Empty Workout"/"Start Routine" before this
async Room read completes finds `session.value == null` (restoration hasn't landed), so the guard doesn't
fire and `start()` overwrites the not-yet-restored session — this is the actual "resetting the current
workout session" bug.

**Belt** (the real fix — await restoration before checking):
```kotlin
// ActiveWorkoutStore.kt
private val _isRestored = MutableStateFlow(false)
val isRestored: StateFlow<Boolean> = _isRestored.asStateFlow()
// init block sets _isRestored.value = true where `restored = true` is today; drop the private var

// WorkoutViewModel.kt
fun startEmpty() {
    viewModelScope.launch {
        activeWorkoutStore.isRestored.first { it }
        if (activeWorkoutStore.session.value != null) return@launch
        activeWorkoutStore.startEmpty()
    }
}
// startRoutine() gets the identical await-then-guard treatment
```

**Suspenders** (UI-level, avoids a flash of an enabled-then-briefly-unresponsive button): add
`startButtonsEnabled: Boolean` to `WorkoutUiState` (true once `isRestored` emits `true` — near-instant
in practice, a local Room read), thread `enabled = state.startButtonsEnabled` into `WorkoutScreen.kt`'s
`PrimaryButton("Start Empty Workout", ...)` (already has an `enabled` param) and `RoutineCard`'s
`AccentOutlineButton("Start Routine", ...)` — **note `AccentOutlineButton` (`ui/components/Buttons.kt`)
does not currently have an `enabled` parameter** (unlike `PrimaryButton`, which does); add one following
`PrimaryButton`'s existing pattern (alpha-dim + `Modifier.semantics { disabled() }` +
`clickable(enabled = enabled, ...)`) before wiring it through.

Low-medium risk, mostly additive. **Sequencing:** do this before item 3 (see item 3's note).

## 9. Overflow "···" menu renders outside its card

`ui/components/OverflowMenu.kt`'s `ExerciseOverflowMenu` uses a raw `Popup(alignment = Alignment.TopEnd)`
with no offset/collision-avoidance against the anchoring card's own bounds (`Popup` renders in a
separate layer, never clipped by the parent `DarkCard`'s `Modifier.clip(shape)`). The menu is currently
`widthIn(min = 158.dp)` (unconstrained max) — on a card narrower than expected, or with a tall
item-count, it can visually spill past the card's edges.

**Decided approach (clamp, not full-width redesign):** cap the menu's width to the card's own width as
an upper bound, keep its existing compact/corner-anchored look otherwise.

- `ExerciseOverflowMenu` gains an `anchorWidth: Dp` parameter; its `Column` becomes
  `Modifier.widthIn(min = 158.dp, max = anchorWidth - 16.dp)` (small inset so it doesn't touch the exact
  card edge) instead of the current unconstrained `widthIn(min = 158.dp)`.
- Position via a custom `PopupPositionProvider` that keeps the menu's right edge anchored to the trigger
  (matching today's effective TopEnd behavior) but clamps the left edge so it can never cross the card's
  own left edge: `x = (anchorBounds.right - menuWidthPx).coerceAtLeast(anchorBounds.right - anchorWidthPx)`,
  `y = anchorBounds.bottom` (opens downward from the trigger, standard dropdown behavior).
- Each card measures its own width via `Modifier.onSizeChanged { cardWidth = with(density) { it.width.toDp() } }`
  applied to the `DarkCard` itself (its outer bounds, before internal padding), stored in a
  `remember { mutableStateOf(0.dp) }`, and passes it as `anchorWidth`.

**Call sites to update** (all 3, confirmed exhaustive via search): `ui/components/ExerciseCard.kt`
(`WorkoutExerciseCard`), `ui/workout/WorkoutScreen.kt` (`RoutineCard`), `ui/history/HistoryScreen.kt`
(`HistoryCard` — also normalize its bespoke inline `Text("···")+clickable` trigger to the shared
`OverflowTriggerButton` composable while here, for consistency with the other two call sites).

Medium risk — touches a shared low-level component plus 3 call sites; `PopupPositionProvider` needs
on-device verification for the trigger-near-bottom-of-screen case (the framework's default screen-edge
clamping still applies as a backstop). **Sequencing:** touches `HistoryScreen.kt` — do after item 1.

## 10. Swipe-to-delete removes immediately; should reveal a button first

Confirmed 3 `SwipeToDismissBox` usages: (a) `ExerciseSetTable.kt`'s `SwipeToDeleteSetRow` — **instant
delete**, calls `onRemove()` directly inside `confirmValueChange` and returns `true`. (b)
`ExerciseLibraryScreen.kt`'s `LibraryRow` — defers to an `AlertDialog` confirm (not instant, but a
dialog rather than an inline button). (c) `WeightHistoryScreen.kt`'s `WeightRow` — also **instant
delete**, same bug as (a).

The requested UX (swipe reveals a persistent delete button; row stays open until it's tapped) is
achievable with `SwipeToDismissBox` as-is: if `confirmValueChange` returns `true` for `EndToStart`
**without** performing the delete inside the lambda, `dismissState.currentValue` settles at
`EndToStart` and stays there — the row does not auto-remove itself; only the caller removing the
underlying list item does that, which we won't do until the real button is tapped.

**Fix for (a) `ExerciseSetTable.kt` and (c) `WeightHistoryScreen.kt`:**
```kotlin
val dismissState = rememberSwipeToDismissBoxState(
    confirmValueChange = { true },  // accept the settle in both directions, no side effect here
)
SwipeToDismissBox(
    state = dismissState,
    enableDismissFromStartToEnd = false,
    enableDismissFromEndToStart = true,
    backgroundContent = {
        Box(
            modifier = Modifier.fillMaxSize()/* existing styling */
                .clickable { onRemove() },   // NEW — the actual, explicit delete action
            contentAlignment = Alignment.CenterEnd,
        ) { Text("Remove"/"Delete", ...) }
    },
) {
    Box(
        modifier = Modifier.fillMaxWidth().background(colors.cardSurface)
            .clickable(enabled = dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                scope.launch { dismissState.reset() }   // tap elsewhere while open closes it again
            },
    ) { content() }
}
```
`ExerciseSetTable.kt`'s existing opaque-backing `Box` (needed because the red background otherwise
bleeds through the `Row`'s `Arrangement.spacedBy` gaps — already commented in the current code) is kept,
just gains the tap-to-close `clickable`. `WeightHistoryScreen.kt` gets the identical treatment.

**For (b) `ExerciseLibraryScreen.kt`: leave as-is.** Custom-exercise deletion is more consequential
(removes it from the whole library; affects any routine referencing it) than removing an empty set row
or a bodyweight entry — its existing `AlertDialog` confirm is *more* deliberate than a swipe-reveal-tap
pattern, not less, so retrofitting it would be a regression in deliberateness for a more consequential
action.

Medium risk — behavioral change to `SwipeToDismissBoxState`; needs on-device testing of: swipe-open →
tap Delete → row disappears; swipe-open → tap elsewhere → row closes without deleting.

---

## Suggested build order (trivial → risky)

1. **§5** Rest timer sound fix — single file, service-internals only.
2. **§2** Time-of-day default workout name — new pure-function file + one-line wiring.
3. **§6** "REP RANGE" header fix — two small edits, existing test file to extend.
4. **§7** Keyboard-covers-input fix — one-line + check two sibling screens.
5. **§1** History tab real initials — ViewModel + factory + one-line UI change.
6. **§8** Restoration race guard — `isRestored` StateFlow + await-then-guard + button disable.
7. **§3** Pause/edit/resume workout timer — new persisted-state fields, new dialog (touches
   `ActiveWorkoutStore.kt` again, after §8).
8. **§9** Overflow menu width/positioning — shared component + 3 call sites (touches
   `HistoryScreen.kt` again, after §1).
9. **§4** Swipe between bottom tabs — `HorizontalPager` restructure, app-wide navigation risk.
10. **§10** Swipe-to-delete reveal-button pattern — Material3 gesture-state-machine change, 2 call sites.

## Verification

**Automated** — `./gradlew :app:testDebugUnitTest` and `:app:connectedDebugAndroidTest` must stay green.
New/extended unit tests: `TimeOfDayLabelTest` (new), `SetFieldSchemaTest` (extended for "REP RANGE"),
`ActiveWorkoutStoreTest`-style coverage for pause/resume/setElapsedSeconds if such a test file exists or
is worth adding given the new persisted-state fields.

**On-device** (`adb`, resolve tap targets from `uiautomator dump` bounds):
1. History tab shows the real user's initials, matching the Profile tab.
2. Start Empty Workout at different times of day (or with a shifted device clock) → title matches
   Morning/Afternoon/Evening/Night correctly at the bucket boundaries.
3. Active Workout → tap the timer → pause → elapsed freezes → edit to a specific mm:ss → resume →
   counts up from the edited value; rest timer (between-set countdown) keeps running independently
   while the main clock is paused.
4. Swipe left/right between History/Workout/Profile tabs; confirm bottom-nav taps still work and stay
   in sync; confirm the active-session banner persists across swipes; rapid double-tap a nav item during
   a swipe doesn't desync the pager from the selected tab.
5. Complete a set with rest enabled → background the app → bell audibly rings at expiry (not just
   vibrates), notification still shows/updates.
6. Routine Editor → toggle rep range on an exercise → header changes from "REPS" to "REP RANGE"
   immediately; toggle off → reverts; check on a narrow-width device that the label doesn't clip.
7. Active Workout with enough exercises to fill the screen → tap the last exercise's REPS field →
   keyboard doesn't hide the field being edited; confirm the value entered is visible while typing.
8. Cold-launch the app and, as fast as possible, tap "Start Empty Workout" (or "Start Routine")
   repeatedly right after the Workout tab appears, with a genuinely in-progress session from a prior run
   still persisted — confirm the existing session is never clobbered (repeat several times to catch the
   race; also confirm the buttons are usable within a perceptibly-instant delay, not noticeably disabled).
9. Open the overflow menu on cards of varying widths/heights (routine card, workout-exercise card,
   history card) — confirm the menu never renders past the card's left/right edges.
10. Swipe a set row (and a weight-history entry) left — confirm it reveals a "Remove"/"Delete" button and
    stays open (does *not* delete on swipe completion); tap the revealed button → row is removed; swipe
    open then tap elsewhere on the row → row closes without deleting. Confirm the Exercise Library's
    custom-exercise swipe still uses its existing AlertDialog confirm (unchanged).

**Explicitly out of scope:** redesigning the overflow menu into a full-width dropdown (considered and
declined in favor of the clamped/compact fix); pausing the rest-timer countdown when the main workout
clock is paused (kept independent, by design); retrofitting Exercise Library's delete confirmation to
match the new swipe-reveal pattern (kept as its more deliberate `AlertDialog` flow).
