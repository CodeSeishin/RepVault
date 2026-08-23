# RepVault — Phase 1 Enhancements

## Context

RepVault is a workout tracker whose UI/behaviour source of truth is the bundled HTML prototype
(`.claude/design/design.html`, governed by `CLAUDE.md`). The prototype-faithful build is complete and
two rounds of bug fixes have shipped on `feature/workout-tracker-app`.

These five enhancements go **beyond** the prototype — they are product additions, not prototype
fidelity work. The prototype has no exercise library, no user profile, no working rest timer, no
per-exercise statistics. So the non-negotiable UI rule in `CLAUDE.md` applies here as *"build new
screens out of the existing design-token components so they look native to the app"*, rather than
"match a prototype screen". Every new screen must be assembled from the existing component library
(`ui/components/*`) and `RepVaultTheme` tokens — no raw hex colours, no stock Material styling.

Goal: a personalised tracker (profile + bodyweight trend), a browsable exercise library with
per-exercise strength analytics, a rest timer that actually works with the phone in your pocket, and
last-session reference data visible while lifting.

## Terminology (authoritative)

These three terms are used loosely in everyday speech and were a live source of ambiguity in the
original request. This glossary is definitive — use these meanings in code, UI copy, and comments:

| Term | Meaning |
|---|---|
| **Exercise** | A body movement, with or without weight (e.g. Bench Press, Pull Up). The library in §1 lists *these*. |
| **Routine** | A set of exercises planned for a session — the template edited in the Routine Editor. |
| **Workout** | A **completed** list of exercises from a session — what History stores. |

Consequences: the §1 library button and screen are labelled **"Exercises"** (not "Workouts"); §5's
info button sits on **exercise** rows; and existing names (`WorkoutRoutine`, `CompletedWorkout`,
`WorkoutExercise`, the Workout bottom-nav tab) already match this glossary and need no renaming.

---

## Shared foundation (do this first)

**Room schema 4 → 5.** `data/local/RepVaultDatabase.kt` already uses
`.fallbackToDestructiveMigration(dropAllTables = true)` with reseed wired into *both* `onCreate` and
`onDestructiveMigration` (the latter was a bug fixed last round — keep it). Bump `version = 5`, add the
new entities to the `@Database` list. No `Migration` classes; dev-stage convention is wipe-and-reseed.

**New persistence follows the existing pattern exactly:**
- Entity in `data/local/Entities.kt` — plain data class, enums as `.name` strings, lists as CSV/JSON
  strings (see `repRangeMinsCsv`, `photoCaptionsJson`). No `TypeConverters`.
- DAO in `data/local/Daos.kt` — `Flow` for `observeX()`, `suspend` for one-shot, `@Insert(REPLACE)` upserts.
- Mapper pair in `data/local/Mappers.kt` (`toDomain()` / `toEntity()`).
- Interface in `domain/repository/Repositories.kt`, Room impl in `data/repo/RoomRepositories.kt`.
- One `val xRepository: XRepository = RoomXRepository(database.xDao())` line in `di/AppContainer.kt`.

**New screens follow the existing pattern exactly:** `@Serializable data object`/`data class` in
`ui/navigation/AppDestination.kt`, a `composable<Dest> { XRoute(...) }` block in `RepVaultNavHost.kt`,
and a `Screen.kt` (stateless) + `ViewModel.kt` + `fun AppContainer.xViewModel()` factory extension trio.
ViewModels are obtained with `appViewModel { it.xViewModel() }`.

**Components to reuse — do not reinvent:**
`SecondaryTopBar`, `StickyHeader`, `DarkCard`, `InnerCard` (`ui/components/Surfaces.kt`) ·
`PrimaryButton`, `SecondaryButton`, `AccentOutlineButton`, `DestructiveOutlineButton`, `TextAction`
(`Buttons.kt`) · `SearchField`, `NameInputField`, `SetValueField`, `DescriptionInputField` (`Inputs.kt`) ·
`SectionLabel`, `MetricCell`, `MetricRow`, `MetricGrid2x2` (`Metrics.kt`) · `SegmentedControl`, `RangeTabs`
(`Segmented.kt`) · `CompactChip` (`Chips.kt`) · `InitialsAvatar` (`Avatar.kt`) ·
`OverflowTriggerButton`, `ExerciseOverflowMenu`, `MenuAction` (`OverflowMenu.kt`) ·
`PickerInitials.of()` (`domain/calc/PickerInitials.kt`).

---

## 1. Exercise Library

Per the glossary above, this screen lists **exercises** (body movements), so both the button and the
screen are labelled **"Exercises"**.

- **Entry point:** new full-width `SecondaryButton`-styled row on the Workout tab
  (`ui/workout/WorkoutScreen.kt`), placed directly under `Start Empty Workout` and above the
  `ROUTINES` section label.
- **New destination** `ExerciseLibrary` + `ui/library/ExerciseLibraryScreen.kt` / `ExerciseLibraryViewModel.kt`.
- **Layout:** `SecondaryTopBar(title = "Exercises", leftText = "Back", rightText = "Create")` with the
  `SearchField` in `bottomContent` — identical structure to `ui/picker/ExercisePickerScreen.kt`.
- **Row:** extract the existing `PickerRow` body from `ExercisePickerScreen.kt` into a shared
  `ExerciseRow` composable in `ui/components/`, parameterised by trailing content (check-circle for the
  picker, info button for the library) so both screens stay visually identical. This is a refactor of
  existing markup, not a new design.
- **Search:** case-insensitive `contains` over name **+ primary muscles + secondary muscles**. Note the
  picker currently searches name + *primary only* (`ExercisePickerViewModel.kt:55`) — widen it to match.
- **Sort:** ascending by name (`sortedBy { it.name.lowercase() }`). Picker keeps its current id order.
- **Create:** reuses the existing `NewExercise` destination unchanged.
- **Delete (custom only):** swipe-to-delete reusing the `SwipeToDismissBox` pattern already established in
  `ui/components/ExerciseSetTable.kt` — including the opaque-backing fix (an opaque `cardSurface` `Box`
  wrapping the sliding content, or the red background bleeds through gaps). Swipe is **enabled only when
  `exercise.isCustom`**; seeded rows are not swipeable. Confirm with an `AlertDialog` before deleting.
- **New API:** `ExerciseDao.deleteCustom(id)` (`DELETE FROM exercises WHERE id = :id AND isCustom = 1` —
  the SQL predicate is the real guard) and `ExerciseRepository.deleteCustom(id)`. Neither exists today;
  `ExerciseDao` currently has only `observeAll/getById/insert/insertAll`.
- **Referential safety:** history is denormalised (`WorkoutExerciseEntity` stores its own name/muscles),
  so past workouts are unaffected. Routines resolve via `mapNotNull { byId[item.exerciseId] }`
  (`RoomRoutineRepository`), so a deleted exercise silently drops out of routines rather than crashing.
  No cascade needed — but say so in the confirm dialog.

## 2. Profile & weight tracking

Today `ui/profile/ProfileScreen.kt:66-79` renders a **hardcoded** `InitialsAvatar("AP")` /
`"Arun Prakash"` / `"@arun · SINCE MAR 2025"`. There is no profile model, no onboarding, no gating.

- **Domain:** `UserProfile(name, ageYears: Int?, heightCm: Double?, createdAtEpochMillis)` and
  `WeightEntry(id, weightKg: Double, recordedAtEpochMillis)`. Store weight in **kg** always and convert at
  the UI boundary via the existing `UnitConverter` (`core/units/WeightUnit.kt`) — same rule as lift weights.
- **Persistence:** `UserProfileEntity` (single row, `@PrimaryKey val id: Int = 0`, mirroring
  `ActiveSessionEntity`) + `WeightEntryEntity`. New `ProfileDao`, `WeightDao`, `ProfileRepository`.
  Current bodyweight = most recent `WeightEntry`, so it lives in one place only.
- **Onboarding gate** in `ui/RepVaultApp.kt`: the existing `LaunchedEffect` that reads
  `prefs.first().startTab` becomes a combined load of `startTab` + `profileRepository.getProfile()`.
  Model as a small sealed state — `Loading` (render a plain `appSurface` box; **no spinner flash**),
  `NeedsOnboarding` (render `OnboardingRoute` *instead of* the NavHost), `Ready` (render the NavHost).
  Gate on profile existence, not a boolean pref, so it can't desync.
- **Onboarding screen** `ui/onboarding/`: name (required), age / height / weight (optional, numeric
  keyboards). Continue button disabled until name is non-blank — reuse the `PrimaryButton(enabled = ...)`
  + `semantics { disabled() }` treatment already in `Buttons.kt`. Submitting writes the profile *and* an
  initial `WeightEntry` when weight was supplied.
- **Profile tab:** swap the hardcoded identity block for real data — `InitialsAvatar` from the name's
  initials, real name, and `"SINCE {MMM YYYY}"` from `createdAtEpochMillis`. Add an `Edit` `TextAction`
  in the header and a new **Bodyweight** `DarkCard` showing current weight + delta since the first entry,
  tappable through to the weight screen.
- **New destinations:** `EditProfile` (same form as onboarding, pre-filled, with Save/Cancel) and
  `WeightHistory`.
- **Weight history screen:** `LineChart` (see §5) of weight over time + `RangeTabs` (3M / 1Y / All) +
  a "Log weight" input row + reverse-chronological entry list with swipe-to-delete.

## 3. Rest timer (background-capable)

Confirmed: **auto-start on set completion**, **foreground service**. Nothing exists today — no service,
no notification channel, no `MediaPlayer`, no `WorkManager`/`AlarmManager` anywhere in the codebase. The
asset is present at **`app/src/main/res/raw/timer_bell.mp3`**. `RestTimerControl` in
`ui/components/SetControls.kt` currently only *selects* a duration; it never counts down.

- **State** in a new `session/RestTimerStore.kt`, mirroring `ActiveWorkoutStore`'s proven design:
  hold `endsAtEpochMillis` and **derive** remaining seconds from a 1s tick (`StateFlow`), never
  accumulate. This is the anti-drift pattern already required by the implementation contract and is what
  makes the countdown correct after backgrounding.
- **Trigger:** in `ActiveWorkoutStore.toggleDone()`, when a set transitions to completed and that
  exercise's `restSeconds > 0`, start the timer. Un-completing does not start one.
- **Service** `service/RestTimerService.kt` — foreground service started with the target timestamp,
  posting an ongoing low-importance notification that updates each second and carries a **Skip** action.
  On expiry: play `R.raw.timer_bell` (`MediaPlayer`, `AudioAttributes` usage `USAGE_ALARM` so it isn't
  swallowed by media focus), vibrate, stop self.
- **Manifest** (`AndroidManifest.xml`, currently has *zero* permissions and *zero* services): add
  `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `POST_NOTIFICATIONS`, `VIBRATE`, and the
  `<service android:foregroundServiceType="specialUse">` declaration with the required
  `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` justification. `targetSdk` is 37, so the typed-FGS and runtime
  notification-permission rules both apply.
- **Permission:** request `POST_NOTIFICATIONS` lazily — on first timer start, not at app launch. If it is
  denied the timer must still work in-app and still ring; only the notification is lost. Never block
  lifting on a permission prompt.
- **UI:** countdown pill in the Active Workout header next to the elapsed timer, with tap-to-skip.
  `RestTimerControl` keeps its existing duration-cycling role.

## 4. PREVIOUS column + set-input sizing & validation

Confirmed: **dedicated column replaces the in-field hints.** Last round's greyed placeholders were
plumbed through `ActiveWorkoutUiState.previousSetsByExerciseId` — that data source is already correct
and stays; only its presentation moves.

All of this is in `ui/components/ExerciseSetTable.kt` and `ui/components/Inputs.kt`.

### 4a. The PREVIOUS cell

- New `PREVIOUS` column, **`SetTableMode.ACTIVE` only** (the Routine Editor is a template — it has no
  history). Result: `SET · PREVIOUS · KG · REPS · RPE · ✓`.
- Remove the `placeholderA` / `placeholderB` / `placeholderRpe` history fallbacks added last round.
  **Keep** the rep-range placeholder (`"6-10"`) — that is a *target*, not history, and the two would
  otherwise fight for the same slot.
- **Format is two lines: `weight × reps` on line 1, `@rpe` on line 2.**

  ```
  SET  PREVIOUS   KG      REPS   RPE    ✓
        80×8
   1    @8.5    [ 92.5 ] [ 8 ]  [8.5]  [✓]

        85×6
   2    @9      [     ] [   ]  [   ]  [ ]

   3      —     [     ] [   ]  [   ]  [ ]
  ```

- Line 2 is **omitted entirely** when the previous set recorded no RPE (line 1 then centres vertically).
  A set index with no prior data at all renders a single em dash `—`.
- Type-aware line 1 via a small formatter: `WEIGHTS` → `"80×8"`, `BODYWEIGHT` → `"8"`,
  `DURATION` → `"2:00"`, `DISTANCE` → `"5 km · 25:00"`, `WEIGHT_DISTANCE` → `"20×0.4"`.
- Styling: `monoChartLabel`-scale mono, `textVeryDim`, tight line height so **both lines fit inside the
  existing 34 dp row height** — the row must not grow taller. Verify; if it does grow, shrink the line
  height rather than the row's other controls.
- The RPE *input* box stays: PREVIOUS shows *last session's* RPE, the box records *this* session's.
- **Tap-to-fill:** tapping a populated cell copies weight/reps/RPE into that row's inputs. This is the
  main reason the column earns its width.

### 4b. Input box widths and validation

Boxes become content-sized instead of equal `weight(1f)` thirds, which is what frees the space for
PREVIOUS. `SET` (38 dp) and the trailing control (32 dp) stay fixed; `PREVIOUS` takes a fixed ~62 dp.

| Box | Accepts | Width sized for |
|---|---|---|
| **KG** | up to 3 integer digits + optionally one decimal place — `137.5`, `92.5`, `100` (max `999.9`) | `"999.9"` |
| **REPS** | up to 2 digits, integer only (max `99`) | `"99"` |
| **RPE** | value ≤ **10**, optionally one decimal place — `10`, `8.5`, `9` | `"10.0"` |

- `SetValueField` has **no validation today** — it is a bare `BasicTextField` with only a
  `keyboardType` hint, so any string is currently accepted. Add an `accept: (String) -> Boolean`
  parameter that gates `onValueChange`, so rejected keystrokes simply don't apply.
- Put the rules in a new **pure, unit-tested** `domain/model/SetInputRules.kt`:
  `acceptWeight`, `acceptReps`, `acceptRpe`. Each must accept the empty string (so the field can be
  cleared) and a lone trailing `"."` mid-typing (so `"92."` → `"92.5"` is reachable).
- Keep the existing `KeyboardType` choices; validation is belt-and-braces over the keyboard hint, and
  is what actually enforces the limits.
- These same rules apply in the Routine Editor's KG/REPS boxes, so wire `accept` at the shared
  `ExerciseSetTable` level rather than per screen.

## 5. Per-exercise stats screen

- **Entry:** info (i) button on exercise rows in **both** the Exercise Library and the Add-Exercise picker
  (both use the shared `ExerciseRow` from §1). New destination `ExerciseDetail(exerciseId: Long)`.
- **New `LineChart` composable** in `ui/components/Charts.kt`. Charts.kt today has only `PercentBar` and
  `TrainingBarChart` — **there is no line chart**. Build it `Canvas`-based: polyline + point dots +
  baseline, accent stroke, `chartBarIdle` for the fill/grid, `monoChartLabel` axis labels, height 132dp to
  match `TrainingBarChart`. Must handle 0 points (empty state) and 1 point (single dot, no line).
- **New `domain/calc/ExerciseStatsCalculator.kt`**, unit-tested, computing over completed `WEIGHTS` sets:
  - Heaviest weight · Best 1RM (reuse the exact `weight × (1 + reps/30)` formula and the
    convert-before-multiply ordering in `domain/calc/OneRepMax.kt` — do not re-derive it) ·
    Best set volume (`max(weight × reps)`) · Best session volume (max per-workout total, reusing
    `VolumeCalculator.totalVolumeKg`).
  - **Set records:** for each distinct weight, the max reps achieved — descending by weight.
  - Time series for the chart: one point per workout date, for the selected metric.
- **Data source:** derive in the ViewModel from `workoutRepository.observeHistory()` + a one-shot
  `exerciseRepository.getById(id)`, exactly as `ProfileViewModel` derives its stats. No new DAO queries —
  history volume is small and this keeps the reactive story consistent.
- **Layout:** `SecondaryTopBar(leftText = "‹ Back")` · exercise name + primary/secondary muscle chips
  (`CompactChip`) · `SegmentedControl` for metric (Heaviest Weight / 1RM / Best Set Volume) ·
  `RangeTabs` for 3 months / 1 year / All time · `LineChart` · `MetricGrid2x2` of the four PRs ·
  `SectionLabel("Set Records")` + weight→best-reps table.
- Reuse `ChartRange` (`domain/model/WorkoutModels.kt`) and the bucketing approach in
  `ChartDataGenerator.buildBuckets` rather than writing new date-range logic.

---

## Suggested build order

Each step compiles and is independently verifiable:

1. Shared foundation — schema v5, entities/DAOs/repos/DI wiring.
2. §4 PREVIOUS column (smallest, self-contained, no new screens).
3. §1 Exercise Library — including the `ExerciseRow` extraction §5 depends on.
4. §5 `LineChart` + `ExerciseStatsCalculator` + stats screen.
5. §2 Profile, onboarding gate, weight history (reuses the `LineChart` from step 4).
6. §3 Rest timer + foreground service (highest platform risk; isolated so it can't block the rest).

## Verification

**Automated** — `./gradlew :app:testDebugUnitTest` and `:app:connectedDebugAndroidTest` must stay green.
New unit tests: `ExerciseStatsCalculator` (heaviest / 1RM / best set / best session / set-records, plus
empty and single-set history); library search+sort filtering; weight-entry ordering and current-weight
selection; previous-set formatting per exercise type, including the no-RPE and no-history cases;
`SetInputRules` (boundary cases — `999.9` ok / `1000` rejected, `99` ok / `100` rejected, `10` ok /
`10.1` rejected, `8.55` rejected, empty and trailing-`"."` accepted). New instrumented tests:
`ProfileDao`, `WeightDao`, `ExerciseDao.deleteCustom` (asserting a **seeded** exercise is *not* deleted).

**On-device** (`adb`, emulator-5554 — resolve tap targets from `uiautomator dump` bounds rather than
eyeballing screenshot coordinates; mis-set coordinates produced a false-positive verification last round):
1. Fresh install → onboarding blocks the app; name-only submit works; app opens on History.
2. Profile tab shows the real name/initials/since-date; Edit round-trips; Bodyweight card → log a weight →
   appears in list and on the line chart.
3. Workout tab → Exercises → search "chest" and "biceps" (matches via secondary muscle); confirm ascending
   order; create a custom exercise; swipe-delete it; confirm a **seeded** exercise cannot be swiped.
4. Info (i) on an exercise with history → stats screen shows correct PRs; verify one metric by hand
   against the logged sets; switch metric and range; check the empty state on a never-performed exercise.
5. Log a session, then start the same routine again → PREVIOUS shows `80×8` over `@8.5`, drops line 2
   when the prior set had no RPE, shows `—` where there is no prior set, and the row height is unchanged
   at 34 dp. Tap-to-fill populates the row. Rep-range targets still show in the REPS field.
   Then probe the input limits by hand: `999.9` accepted / `1000` refused in KG, `99` / `100` in REPS,
   `10` and `8.5` accepted but `10.1` and `8.55` refused in RPE; each box still clears to empty.
6. Check off a set → rest timer auto-starts → **background the app** → notification counts down →
   bell fires at zero with the screen off. Repeat with notifications denied: in-app countdown and bell
   must still work.
7. Confirm a fresh install still seeds 28 exercises + 4 routines with **zero** workout history.

**Explicitly out of scope:** editing/deleting seeded exercises; multi-user profiles; syncing profile or
weight to a backend (`SyncRepository` remains the documented mock); rest-timer auto-advance between sets.
