# Workout Tracker (HevyClone) — Android Implementation Plan

## Context

`D:\Projects\HevyClone` is an untouched Android Studio Compose template: `MainActivity.kt` renders `Greeting("Android")`, `ui/theme/` holds the default purple/dynamic-color scheme, and `res/values/themes.xml` inherits `android:Theme.Material.Light.NoActionBar`. None of the product exists.

What does exist is a full specification set — `CLAUDE.md`, `.claude/spec/{ui-spec,design-system,navigation,implementation-contract}.md`, and the bundled prototype at `.claude/design/design.html`. (Both `CLAUDE.md` and `implementation-contract.md` §25 refer to these as `docs/*.md`; they actually live in `.claude/spec/`.)

The prototype has been fully extracted and is now understood at source level, which materially changes several parts of this plan versus what the prose specs describe. See §2 for the extraction and §13 for every point where the prose specs are wrong.

Goal: build the complete app — three root tabs, five secondary screens, a live workout session, persistent local storage — treating the prototype as the visual source of truth. This plan covers CLAUDE.md's full 13-step workflow.

---

## 1. Decisions already made

| Question | Decision |
|---|---|
| Persistence | **Room** (exercises, routines, workouts, sets, active-session recovery) + **DataStore** (unit, start tab, default rest, PR badges) |
| Dependency injection | **Manual `AppContainer`** on the Application class + `viewModelFactory` — no Hilt, no KSP for DI |
| Seed data | **Full prototype fixtures** — 28 exercises, 4 routines, 3 history workouts |
| Scope | **Full 13-step order**, design tokens through visual regression pass |

### Product requirements that override prototype behavior

These four are **priority-1 requirements** under `implementation-contract.md` §1, and deliberately deviate from the extracted prototype. Each must be commented at its implementation site as a `[PRODUCT OVERRIDE]`.

| # | Prototype does | We do instead |
|---|---|---|
| 1 | Volume = `Σ (a × b)` over **all** sets, any exercise type | Volume sums **completed sets of weight-based types only** |
| 2 | `discardActive` sets `tab:'home'` → lands on **History** | Discard Workout returns to **Workout** (`navigation.md` §8) |
| 3 | Muscle split = `round(100 / min(4, n))` per exercise, first 4 only, duplicates kept | **Volume-weighted split with muscles deduped** |
| 4 | Profile/History stat numbers hardcoded in markup (`128` / `164` / `41`) | **Derived from the Room database** |

Consequence of #4: with only the 3 seeded workouts the header reads `3 WORKOUTS · 3 H TOTAL`, not `128 WORKOUTS · 164 H TOTAL`. That divergence from the prototype screenshot is intended.

---

## 2. Prototype extraction — the real source of truth

`design.html` is 692,874 bytes / 386 lines. It is a bundler wrapper; the app is one JSON-escaped string.

| Region | Location | Content |
|---|---|---|
| Unpacker wrapper | lines 1–369 | loader CSS, SVG poster, blob-URL unpack script. Not app-related. |
| `__bundler/manifest` | **line 372** | 33 resources → `{mime, compressed, data(base64)}`. Holds the fonts. |
| `__bundler/ext_resources` | line 374 | React 18.3.1 UMD — **unused by the app** |
| `__bundler/template` | **line 384** | 74,231 decoded chars — **the entire app** |

Manifest entry `0f54c081-…` is the `dc-runtime` (`sc-if`/`sc-for` interpreter) only — no app markup or styling. Ignore it.

Offsets inside the decoded template: `@font-face` block 362–11,166 · global CSS 11,166–11,604 · phone shell 11,622 · History 12,659 · Workout 16,565 · Profile 18,687 · Detail 23,071 · Routine Editor 28,046 · Active 34,299 · Picker 40,941 · Custom Exercise 43,560 · bottom nav 47,050 · "PROTOTYPE NOTES" sidebar 48,066 (presentation chrome — **do not implement**) · `class Component extends DCLogic` 49,672–74,231.

**Step 0 of implementation** is to re-extract these to the scratchpad so the markup/CSS/logic can be read directly while building each screen:

```bash
cd "D:/Projects/HevyClone/.claude/design"
S="<scratchpad-dir>"
node -e '
const fs=require("fs"),zlib=require("zlib"),S=process.argv[1];
const L=fs.readFileSync("design.html","utf8").split("\n");
const t=JSON.parse(L[383]), m=JSON.parse(L[371]);
fs.writeFileSync(S+"/template.html",t);
fs.writeFileSync(S+"/app-markup.html",t.slice(11604,48647));
fs.writeFileSync(S+"/fontface.css",t.slice(362,11166));
fs.writeFileSync(S+"/global.css",t.slice(11166,11604));
fs.writeFileSync(S+"/DCLogic.js",t.slice(49672));
fs.mkdirSync(S+"/fonts",{recursive:true});
const re=/@font-face \{\s*font-family: .([^"\x27]+).;\s*font-style: (\w+);\s*font-weight: (\d+);[^]*?src: url\("([0-9a-f-]+)"\)/g;let x,n=0;
while((x=re.exec(t)))fs.writeFileSync(S+"/fonts/"+x[1].replace(/ /g,"")+"-"+x[3]+"-"+(n++)+".woff2",Buffer.from(m[x[4]].data,"base64"));
' "$S"
```

`app-markup.html` and `DCLogic.js` are the per-screen reference for step 5's "inspect the corresponding prototype section" loop.

---

## 3. Fonts — solved, they are in the bundle

**30 real WOFF2 files are embedded** in the manifest (`compressed:false`, mime `font/woff2`, 378,148 bytes total). No Google Fonts stylesheet is fetched — the two `<link rel="preconnect">` tags in `<helmet>` are vestigial.

| Family | Weights present | Subsets each |
|---|---|---|
| Barlow | 400, 500, 600, 700, 800 | vietnamese, latin-ext, latin |
| IBM Plex Mono | **400, 500, 600 only** | cyrillic-ext, cyrillic, vietnamese, latin-ext, latin |

All `font-style: normal` — **no italics**. Android cannot load WOFF2 directly, but WOFF2 is a Brotli-compressed TTF, so decompression is lossless and offline:

```bash
python -m pip install fonttools brotli
python -c "from fontTools.ttLib.woff2 import decompress; decompress('Barlow-400-2.woff2','barlow_regular.ttf')"
```

Take the **latin** subset of each weight (~211 KB for all 8 faces) into `app/src/main/res/font/` as `barlow_{regular,medium,semibold,bold,extrabold}.ttf` and `ibm_plex_mono_{regular,medium,semibold}.ttf`. Both families are SIL OFL 1.1 — redistributable; add the license text to `assets/`. If `fonttools` is unavailable, fall back to downloading the same faces from Google Fonts (these are the stock binaries).

**Constraint this imposes:** IBM Plex Mono tops out at weight 600. No mono text may be styled `Bold(700)` — `design-system.md`'s `metric: 600–700` row is wrong; the prototype uses 600 everywhere for mono.

---

## 4. Build configuration

**`gradle/libs.versions.toml`** — add:
- `androidx.navigation:navigation-compose` (type-safe routes)
- `org.jetbrains.kotlin.plugin.serialization` + `kotlinx-serialization-json`
- `androidx.lifecycle:lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`
- `androidx.room:room-runtime`, `room-ktx`, `room-compiler` + `com.google.devtools.ksp` plugin (KSP version must match Kotlin 2.2.10)
- `androidx.datastore:datastore-preferences`
- Test: `kotlinx-coroutines-test`, `androidx.room:room-testing`

**`app/build.gradle.kts`** — apply `ksp` and `kotlin.plugin.serialization`; add dependencies; `ksp { arg("room.schemaLocation", "$projectDir/schemas") }`. Keep `minSdk 27` / `targetSdk 36`. Note `org.gradle.configuration-cache=true` is already on — verify KSP doesn't break it, and disable per-project if it does.

**`res/values/themes.xml`** — the current `android:Theme.Material.Light.NoActionBar` parent causes a **white launch flash** before Compose draws. Replace:

```xml
<style name="Theme.HevyClone" parent="android:Theme.Material.NoActionBar">
    <item name="android:windowBackground">@color/app_surface</item>   <!-- #0B0D10 -->
    <item name="android:statusBarColor">@android:color/transparent</item>
    <item name="android:navigationBarColor">@android:color/transparent</item>
    <item name="android:windowLightStatusBar">false</item>
</style>
```

Keep `enableEdgeToEdge()` and the existing `android:windowSoftInputMode="adjustResize"` (required by contract §18).

---

## 5. Package structure (single `:app` module)

One module; the layering below enforces the contract's UI → ViewModel → Repository direction without Gradle-module ceremony.

```
com.shadowhokageforge.hevyclone/
  HevyApplication.kt              Application, owns AppContainer
  MainActivity.kt                 setContent { HevyTheme { HevyApp() } }
  di/AppContainer.kt              db, datastore, repositories, session stores, VM factories

  core/
    format/Formatters.kt          timerLabel, durationLabel, restLabel, numberGrouping, dates
    units/WeightUnit.kt           KG/LB + UnitConverter — the ONLY conversion site
    time/TimeSource.kt            injectable clock; makes timer tests deterministic

  domain/
    model/                        Exercise, ExerciseType, SetFieldSchema, SetStatus,
                                  WorkoutSet, WorkoutExercise, Routine, CompletedWorkout,
                                  MuscleSplitSlice, PickerTarget, ChartMetric, ChartRange,
                                  SyncState, ProfileStats, UserPrefs
    calc/                         VolumeCalculator, OneRepMax, MuscleSplitCalculator,
                                  ChartDataGenerator, PersonalRecordDetector
    repository/                   ExerciseRepository, RoutineRepository, WorkoutRepository,
                                  PreferencesRepository, SyncRepository  (interfaces only)

  data/
    local/                        HevyDatabase, entities, DAOs, TypeConverters, SeedData
    prefs/                        DataStorePreferencesRepository
    repo/                         Room-backed impls + MockSyncRepository

  session/
    ActiveWorkoutStore.kt         cross-screen live session, StateFlow + persisted snapshot
    RoutineDraftStore.kt          cross-screen routine draft

  ui/
    theme/                        HevyColors, HevyTypography, HevyShapes, HevySpacing, HevyTheme
    components/                   shared primitives (§7)
    navigation/                   AppDestination, HevyNavHost, back handling
    root/RootScaffold.kt          tab host + bottom nav
    history/ workout/ detail/ routine/ active/ picker/ newexercise/ profile/
                                  each: Screen.kt, ViewModel.kt, UiState.kt, local components
```

`AppContainer` is built in `HevyApplication.onCreate()` and reached via a `LocalAppContainer` CompositionLocal; ViewModels use explicit `viewModelFactory { initializer { … } }`. No singleton mutable UI state (contract §4).

There is **no `ui/icons/` package**. The prototype has zero icons — see §7.

---

## 6. Step 1 — Design tokens and theme

Replace `ui/theme/{Color,Type,Theme}.kt` wholesale; delete `Purple80` and friends.

### `HevyColors` — corrected against the bundle

`design-system.md`'s table has real errors. Use these values:

```kotlin
@Immutable
data class HevyColors(
  // surfaces
  val background: Color,          // #07080A  outer page
  val appSurface: Color,          // #0B0D10  phone/app canvas
  val navigationSurface: Color,   // #0E1115
  val inputSurface: Color,        // #101317  inputs, chart track, preview panel
  val cardSurface: Color,         // #15181D
  val controlSurface: Color,      // #1E2329
  val elevatedSurface: Color,     // #22272F  ALSO the menu surface
  val segmentSelected: Color,     // #2A3038  selected metric segment  (NEW)
  // text
  val textPrimary: Color,         // #EEF1F5
  val textBody: Color,            // #AEB4BF  descriptions, centered header labels
  val textSoft: Color,            // #CFD4DC  split names, unselected chips, "+ Add Set"
  val textValue: Color,           // #DFE3E9  preview names, note input, detail set values (NEW)
  val textNeutral: Color,         // #98A0AB  initials tiles, count chips, normal set tag (NEW)
  val textTertiary: Color,        // #8B929D
  val textMuted: Color,           // #767D88
  val textDim: Color,             // #6B7280  section labels
  val textVeryDim: Color,         // #5C636D  table/chart labels, inactive nav
  // accent
  val accent: Color,              // #FF6A3D
  val accentLight: Color,         // #FF8A63  exercise titles, selected chip text
  val accentDark: Color,          // #B93A13  profile avatar gradient end
  val accentDeep: Color,          // #C23F18  header avatar gradient end
  // status
  val statusWarmup: Color,        // #FFC857
  val statusFailure: Color,       // #FF5F56
  val statusDrop: Color,          // #5AA9FF
  val statusPositive: Color,      // #7AD1A5
  // overlays / translucents
  val borderFaint: Color,         // white .05  preview panel                      (NEW)
  val borderSubtle: Color,        // white .06  sticky header divider, note input
  val borderCard: Color,          // white .07  cards
  val borderDefault: Color,       // white .08  nav divider, chips, search
  val borderControl: Color,       // white .09  name input, Edit Workout Session
  val borderStrong: Color,        // white .12  menu
  val ringUnselected: Color,      // white .20  picker check ring                   (NEW)
  val accentTint: Color,          // accent .10  picker selected bg
  val accentTintStrong: Color,    // accent .14  chips, done fields, range tab
  val accentBorderSoft: Color,    // accent .35  Start Routine border
  val accentRing: Color,          // accent .50  picker selected border
  val accentGlow: Color,          // accent .80  CTA shadow  (NOT .50)              (FIXED)
  val chartBarIdle: Color,        // accent .32                                     (NEW)
  val headerScrim: Color,         // #0B0D10 @ .93  sticky headers                  (NEW)
  val menuShadow: Color,          // black .60                                      (NEW)
  val destructiveBorder: Color,   // #FF5F56 @ .30  Discard buttons                 (NEW)
  val photoStripeA: Color,        // #1C2027                                        (NEW)
  val photoStripeB: Color,        // #171A20                                        (NEW)
)
```

Corrections vs. `design-system.md`: `menuSurface #20252C` **does not exist** in the bundle (menus are `#22272F`); the doc and `ui-spec.md` contradict each other on `textSecondary` (both `#AEB4BF` and `#CFD4DC` are real, for different roles — split above); `accentShadow` is `.80`, not `.50`.

### `HevyTypography`

Named roles, not Material roles. Exact values from the bundle CSS, with mono capped at weight 600:

| Role | Family / weight / size | Extras |
|---|---|---|
| `pageTitle` | Barlow 800 / 27 | ls −0.02em |
| `detailTitle` | Barlow 800 / 25 | ls −0.02em |
| `profileName` | Barlow 700 / 21 | ls −0.01em |
| `cardTitle` | Barlow 700 / 18 | ls −0.01em |
| `routineTitle` | Barlow 700 / 16.5 | |
| `nameInput` | Barlow 600 / 17 | |
| `exerciseTitle` | Barlow 600 / 15 | |
| `pickerName` | Barlow 600 / 14 | |
| `body` | Barlow 400 / 13.5 | lh 1.45 (1.5 on detail) |
| `bodyStrong` | Barlow 600 / 13.5 | |
| `buttonLarge` / `buttonMed` / `buttonSmall` | Barlow 700 / 15.5, 700 / 14, 600 / 12 | |
| `monoLabel` | Mono 500 / 9.5 | ls 0.08em |
| `monoSectionLabel` | Mono 500 / 10 | ls 0.12em |
| `monoTableHeader` | Mono 500 / 9 | ls 0.08em |
| `monoMeta` | Mono 500 / 11.5 | |
| `monoValue` | Mono 500 / 13–13.5 | set inputs, detail values |
| `monoMetricSm` / `Md` / `Lg` / `Xl` | Mono 600 / 15, 16, 19, 24 | ls −0.02em on Xl |
| `monoTimer` | Mono 600 / 20 | |
| `monoTab` | Mono 600 / 10.5 | ls 0.06em |
| `monoChartLabel` | Mono 500 / 8.5 | ls 0.02em |

Every role carries explicit `lineHeight` and `letterSpacing` — the mono letter-spacing is visible at these sizes and must be reproduced.

### `HevyShapes` / `HevySpacing`

`largeCard 18` · `card 16` · `metricCard 13–14` · `button 13` · `buttonSmall 11` · `input 12` · `smallControl 8` · `chipPill CircleShape` · `previewPanel 13` · `photoTile 12` · `countChip 6`.
`space2…space32` per `design-system.md` §4, plus `screenHorizontal 16.dp`, `headerHorizontal 20.dp` (root) / `16.dp` (secondary), `cardGap 12–14.dp`, `sectionGap 22.dp`.

### `HevyTheme`

Provides the four CompositionLocals **and** wraps `MaterialTheme` with a `darkColorScheme` mapped onto the tokens (`primary = accent`, `background/surface = appSurface`, `surfaceVariant = controlSurface`, `error = statusFailure`, matching `onX`) so stray Material infrastructure still renders in-palette. `dynamicColor` and the light scheme are deleted; `isSystemInDarkTheme()` is never consulted (`design-system.md` §16).

**Guardrail (contract §14):** no `Color(0xFF…)` and no token-equivalent raw `.dp`/`.sp` inside screen composables. Literals live only in `ui/theme/`.

---

## 7. Step 2 — Shared components and root scaffold

**There are no icons in the prototype.** Every "icon" is either a bare `<span>` rectangle/circle or a text glyph: `···` `‹ Back` `✓` `✕` `▾` `→` `·`. `design-system.md` §14's "18–20 dp vector icons" guidance does not describe the artifact. Reproduce shapes with `Box`/`Canvas` and glyphs as `Text`, and attach `contentDescription`/`stateDescription` semantics to each (contract §16).

Build these before any screen so no screen invents a variant (contract §13):

| Component | Key specifics from the bundle |
|---|---|
| `StickyHeader` | `headerScrim` (#0B0D10 @ .93) + bottom `borderSubtle` hairline. Compose has no backdrop blur below API 31; the high-alpha scrim reads identically here. Padding `6/20/12` root, `6/16/12` secondary, `6/16/10` picker. |
| `SecondaryTopBar` | left action / centered Barlow 600 13 `textBody` label / right action. Not `TopAppBar`. Left `textTertiary` (Detail's `‹ Back` is `accent`), right `accent`, Save/Create weight 700. |
| `PrimaryButton` | accent fill, `#0B0D10` label, radius 14, padding 16, Barlow 700 15.5, `shadow(0,10,24,-10, accentGlow)`. Variants: with-glow (Start Empty, picker CTA) and without (Add Exercise, radius 13 / 14.5sp). |
| `SecondaryButton` | `controlSurface` + `borderDefault`. |
| `AccentOutlineButton` | `elevatedSurface` + `accentBorderSoft` border + accent text, radius 11 — "Start Routine". |
| `DestructiveOutlineButton` | transparent + `destructiveBorder` + `statusFailure`, radius 13 — Discard Routine / Discard Workout. |
| `DarkCard` / `InnerCard` | `cardSurface`+`borderCard`+radius 16–18 / `inputSurface`+`borderFaint`+radius 13. |
| `MetricCell` + `MetricGrid` | mono value over `monoLabel`; 3-col (history 15sp, active 16sp) and 2×2 (detail 19sp) and profile (24sp). |
| `SectionLabel` | `monoSectionLabel`, `textDim`, uppercase. |
| `CompactChip` | pill, padding 8/13, Barlow 600 12.5. Unselected `cardSurface`/`borderDefault`/`textSoft`; selected `accentTintStrong`/`accent`/`accentLight`. Not `AssistChip`. |
| `SetValueField` | `BasicTextField`, height 34, radius 8, `inputSurface` (or `accentTintStrong` when done), border `borderSubtle`, mono 500 13.5 centered. Not `OutlinedTextField`. |
| `SearchField` | full width, `cardSurface`, `borderDefault`, radius 11, padding 10/12, Barlow 400 14. Lives **inside** the sticky header. |
| `SetStatusBadge` | radius 8, height 34, mono 600 12.5. `W` → `#FFC857` on warmup-tint (.14); `F` → `#FF5F56` on .14; `D` → `#5AA9FF` on .14; normal → `textNeutral` on `controlSurface`. **The normal label is a running counter of untagged sets only** — a W-tagged set does not consume a number. |
| `SetCompleteToggle` | `✓`, radius 8, height 34; done = `accent` bg / `#0B0D10` fg, else `controlSurface` / `textVeryDim`. |
| `RestTimerControl` | text button `Rest timer: {label}`, accent, Barlow 600 12.5. Cycles `[0,30,45,60,90,120,180]`. |
| `ExerciseOverflowMenu` | `···` button 30×26 radius 8 on `controlSurface`; popup `elevatedSurface` + `borderStrong` + radius 12 + padding 5 + minWidth 158 + `menuShadow`. Items Barlow 500 13, padding 9/11, radius 8; "Remove exercise" in `statusFailure`. Custom `Popup`, not `DropdownMenu`. |
| `SegmentedControl` | container `inputSurface` radius 9 padding 3; button radius 7 padding 6/9 Barlow 600 11; selected `segmentSelected`/`textPrimary`, else transparent/`textMuted`. |
| `RangeTabs` | separate style from `SegmentedControl`: top divider, gap 4, each `flex:1` radius 9 padding 8 Barlow 600 12; selected `accentTintStrong`/`accent` border/`accentLight`, else transparent/`borderDefault`/`textTertiary`. Labels `3 months` / `1 year` / `All time`. |
| `PercentBar` | grid `82dp / 1f / 34dp`, track height 8 radius 5 `inputSurface`, fill from palette `[accent, statusWarmup, statusDrop, statusPositive][i % 4]`. |
| `TrainingBarChart` | `Canvas`, height 132, gap 3, bars full-column width, radius `4,4,2,2`, `minHeight 3`, label gap 6. Last bar `accent`, others `chartBarIdle`. |
| `InitialsAvatar` | circle with `linearGradient(145°, accent → accentDeep)` at 38dp (header) / `accent → accentDark` at 62dp (profile); label `#0B0D10`. |
| `PhotoPlaceholderStrip` | 148×112, radius 12, `borderDefault`, 135° repeating stripe `photoStripeA 0–6px / photoStripeB 6–12px`, caption bottom-left mono 500 9. Horizontal scroll with snap. |
| `HevyBottomNav` | `navigationSurface`, top `borderDefault` hairline, padding `8/10/22`, 3 equal columns. Icon = plain `Box` per tab: **History 18×14 r4 · Workout 20×8 r3 · Profile 17×17 circle**. Label `monoTab`. Active `accent`, inactive `textVeryDim`. Plus `navigationBarsPadding()`. |

`RootScaffold` owns the selected `RootTab` and swaps History/Workout/Profile **in place** — it never pushes a nav destination (`navigation.md` §9). The bottom bar renders only when no secondary destination is on the stack.

The prototype's 390×844 phone frame, 46px shell radius, and faux `9:41` status bar are **presentation chrome and are not implemented** (CLAUDE.md "Target viewport"); the real system bars take their place.

---

## 8. Steps 3–10 — Screens

Each screen gets `Screen.kt` (stateless: `UiState` + callbacks), `ViewModel.kt` (`StateFlow<UiState>`), and screen-local components. Per-screen loop per CLAUDE.md: read the `ui-spec.md` section → open the matching offset in `app-markup.html` → build the smallest reusable components → compare → touch no other screen.

**3. History** — sticky header (`History` 800/27, subtitle `{n} WORKOUTS · {h} H TOTAL` mono 500 12 `textMuted`, 38dp `AP` avatar). Body padding `14/16/24`, gap 14. Card: header row (title 700/18, timestamp mono 11.5, `···`), description, 3-col TIME/VOLUME/PRs (PRs value `statusWarmup`), optional photo strip, inner preview panel (margin `14/12/12`, first 3 exercises, 22×22 count chip `{n}×`, name `textValue`), accent more-link — `See {n-3} more exercises →` when >3 exercises else `See workout details →`.

**4. Workout** — body padding `18/16/24`, gap 22. `Start Empty Workout` primary-with-glow. `ROUTINES` label (mono 500 10.5, ls .12em) + `+ New Routine` (`controlSurface`, radius 9, padding 7/12). Routine cards gap 10, padding `14/14/12`: name 700/16.5, exercise names joined `' · '` (Barlow 400 12.5, lh 1.4, `textTertiary`), `Edit` (`textMuted` 600/12), full-width `Start Routine` accent-outline.

**5. Workout Detail** — `‹ Back` (accent) / `Workout` / `Edit`. Body `16/16/26` gap 18. Timestamp mono 11.5, title 800/25, description 13.5/1.5. 2×2 grid DURATION / VOLUME / SETS / RECORDS (RECORDS value `statusWarmup`). Muscle Split card. Exercise cards radius 16 padding `13/14`, name `accentLight` 600/15, muscle mono 10. Set table grid `34dp / 1f / auto`, headers `SET` / `{colLabel}` / `1RM`; value string per type, `RPE {v}` appended with 3 spaces either side; 1RM column shows `—` for non-weight types or blank weight. `Edit` and `Edit Workout Session` render but do nothing — `[PROTOTYPE LIMITATION]`, confirmed: neither has a click handler in the bundle.

**6. Routine Editor** — Cancel / `Create Routine`|`Edit Routine` / Save. Name input `cardSurface` radius 13 padding 14 Barlow 600 17, placeholder `Routine name`. Exercise card: name/muscle, overflow menu, **note input** (`Add a note…`), rest control, set grid **`42 / 1f / 1f / 46 / 30`** gap 7, `+ Add Set`, and the last column is **`✕` remove-set**. Header `labelB` is a **button** `{label} ▾` in accent — the rep-range toggle. `+ Add Exercise` (accent, no glow), `Discard Routine` shown only when the draft has items. Save trims the name, falls back to `New Routine`, upserts by id, pops to Workout.

**7. Exercise Picker** — Cancel / `Add Exercise` / Create. Search inside the header. List padding `12/16/96` gap 7. Row radius 13 padding 11/12, gap 11: 34×34 initials tile (radius 9, `elevatedSurface`, mono 600 12), name 600/14, muscle line `{"CUSTOM · " if custom}{MUSCLE}` mono 10.5, 22dp check circle (1.5dp ring). Selected → bg `accentTint`, border `accentRing`, circle filled accent with `✓`. Bottom CTA bar only when ≥1 selected: gradient scrim `appSurface 55% → transparent`, padding `12/16/20`, label `Replace Exercise` in replace mode else `Add {n} Exercise{s}`. Search: `name.contains(q) || muscle.contains(q)`, case-insensitive, trimmed.

**8. New Exercise** — Back / `New Exercise` / Create (accent when `name.trim()` non-empty, else `textVeryDim`). Body `16/16/28` gap 20. Name input as routine input, placeholder `Exercise name`. Sections `EQUIPMENT` (9) / `PRIMARY MUSCLE GROUP` (20) / `SECONDARY MUSCLE GROUP` (`None` + 20 = 21) / `EXERCISE TYPE` (8), chips wrap gap 7. Type rows are full-width cards radius 13 padding 11/13: label 600/13.5 + units mono 10 `accentLight` on one row, example Barlow 400 11.5 `textMuted` below. Create with an empty name is a **silent no-op** in the prototype — we keep the same visual treatment but also disable the click and add `semantics { disabled() }`.

**9. Active Workout** — header: session name uppercased mono 600 11 ls .08em `textMuted`, timer mono 600 20 accent, `Finish` accent radius 11. Body `14/16/26` gap 13. 3-col summary VOLUME / SETS / EXERCISES (radius 13, padding 10, value mono 600 16). Exercise cards as the editor **except**: no note input, set grid **`38 / 1f / 1f / 44 / 32`** gap 6, `labelB` header is a plain non-interactive label (**no rep-range toggle here**), field backgrounds turn `accentTintStrong` when the set is done, and the last column is the **`✓` done toggle** (no remove-set). `+ Add Set`, `+ Add Exercise`, `Discard Workout` always shown.

**10. Profile** — body `20/16/26` gap 20. 62dp avatar + `Arun Prakash` 700/21 + `@arun · SINCE MAR 2025` mono 11.5. 3 stat cards (radius 14, value mono 600 24, `41 PRs` in `statusWarmup`) — **derived from the database** per override #4. Chart card radius 18 padding `16/14/12`: caption `{TOTAL VOLUME|TRAINING TIME} · {LAST 3 MONTHS|LAST 12 MONTHS|ALL TIME}` mono 9.5 ls .1em, total mono 600 21, metric `SegmentedControl`, chart, `RangeTabs`. Cloud sync card radius 16 padding 14: title 600/14.5, status mono 11 (`2 SESSIONS PENDING UPLOAD` → `UPLOADING {n} SESSIONS` → `LAST SYNCED JUST NOW`), button radius 11 padding 10/16 Barlow 700 13 minWidth 96, idle `elevatedSurface`/accent `Sync now`, syncing `controlSurface`/`textMuted` `Syncing…`.

### Set field schema — one function drives every table

`fun ExerciseType.fieldSchema(unit: WeightUnit, repRange: Boolean): SetFieldSchema` (contract §8). Column labels and placeholders, verbatim from the bundle:

| Type | labelA | labelB | phA | phB |
|---|---|---|---|---|
| `weights` | `KG`/`LB` | `REPS` | `0` | `0` |
| `bodyweight` | `—` | `REPS` | `—` | `0` |
| `duration` | `—` | `TIME` | `—` | `0:00` |
| `distance` | `KM`/`MI` | `TIME` | `0` | `0:00` |
| `weightdistance` | `KG`/`LB` | `KM`/`MI` | `0` | `0` |

Rep-range override: when `repRange && type in {weights, bodyweight}` → `labelB = "REP RANGE"`, `phB = "8-12"`. RPE placeholder is the literal en dash `–`.

**Important:** the bundle collapses the 8 *display* types down to 5 *internal* types via `typeMap` — `Weighted Bodyweight` and `Assisted Bodyweight` both map to `weights`, and **`Duration & Weight` maps to `duration`** (its weight field is silently dropped). We keep the 8 display types on `Exercise` for the New Exercise screen's chips, and derive the field schema from the 5 internal types, exactly as the prototype does. `[ASSUMPTION]` — flagged rather than "fixed", since fixing it would change field layouts the prototype defines.

---

## 9. Navigation

Type-safe Navigation Compose with `@Serializable` routes (`navigation.md` §12):

```kotlin
@Serializable data object Root
@Serializable data class WorkoutDetail(val workoutId: String)
@Serializable data class RoutineEditor(val routineId: String? = null)
@Serializable data object ActiveWorkout
@Serializable data class ExercisePicker(val target: PickerTargetArg, val replaceIndex: Int = -1)
@Serializable data object NewExercise
```

- `Root` is one destination holding tab state internally — tabs never stack.
- **Picker results** do not go through `SavedStateHandle`. The route's `target` names a `PickerTarget` (`RoutineDraft` or `ActiveWorkout`); on confirm the picker ViewModel calls `RoutineDraftStore.addExercises/replaceAt` or `ActiveWorkoutStore.…` and pops. This mirrors the prototype's `pickerFor` / `replaceIdx` fields.
- **Fixes a real prototype bug:** in the bundle `pickerFor` is `'draft'|'active'` and both `cancelPick` and `confirmPick` do `screen: pickerFor` — but the routine editor's screen id is `'routine'`, not `'draft'`. Opening the picker from the Routine Editor and then cancelling *or* confirming leaves `screen:'draft'`, which matches no `sc-if` **and** hides the bottom nav → a **dead blank screen**. A typed `PickerTarget` makes this unrepresentable. Documented as an intentional deviation.
- **New Exercise** persists the custom exercise, then returns to the picker with it pre-selected via a one-shot `pendingSelection` — never to Workout (`navigation.md` §7).
- **Replace mode** applies only `picked.first()` even though multi-select stays enabled, matching the bundle.
- **Back priority** (`navigation.md` §10): open overflow menu closes first → picker → parent → New Exercise → picker → Routine Editor → discard draft → Active Workout → discard confirmation (never silent loss, contract §19) → Detail → History → system.
- `Finish` pops Active Workout off the stack and sets the root tab to History. `Discard` pops and sets the root tab to **Workout** (product override #2).

---

## 10. Session state and the live timer

`ActiveWorkoutStore` lives in `AppContainer` so it outlives individual destinations.

- `StateFlow<ActiveWorkout?>`, where `ActiveWorkout` = `sessionId`, `title`, `startedAtEpochMillis`, `List<WorkoutExercise>`.
- Elapsed time is **derived, never accumulated** (contract §6): a 1 s tick flow combined with `startedAtEpochMillis`. The prototype's `elapsed++` interval drifts and dies on process recreation; ours does not. Format: `m:ss` under an hour, `h:mm:ss` at or over — `0:07`, `7:05`, `1:02:09`.
- Every mutation writes a debounced JSON snapshot to a single-row Room table, so an interrupted session survives process death (`navigation.md` §13, highest recovery priority).
- Mutations: `addExercises`, `replaceAt`, `removeAt`, `moveUp`/`moveDown`, `addSet`, `removeSet`, `updateField`, `cycleStatus`, `toggleDone`, `cycleRest`, `toggleRepRange`, `setNote`.
- `finish()` computes sets, volume, duration, PRs, and muscle split; inserts a `CompletedWorkout`; clears store and snapshot.
- `discard()` clears both.

`RoutineDraftStore` is the same shape without the timer. Both survive the picker round-trip, which is why the draft cannot live in a screen ViewModel.

The prototype ticks the timer even while the picker or custom-exercise screen is open, and has no pause. Preserve that: the timer is tied to the session, not the visible screen.

---

## 11. Calculations — one home each, in `domain/calc/`

| Calculation | Implementation |
|---|---|
| **Volume** | `Σ weightKg × reps` over **completed sets of weight-based types** (override #1). Display via `volumeLabel = numberGrouped(convert(kg)) + " " + unit`. |
| **Estimated 1RM** | `round(convert(weight) × (1 + reps / 30))`. Note the prototype converts to display unit **before** multiplying — reproduce exactly, since rounding differs otherwise. Weight types with a non-blank weight only; else `—`. |
| **kg → lb** | `round(kg × 2.205)` — **only** in `UnitConverter`, called at the UI boundary. Storage is always kg (contract §7). |
| **Distance** | `KM`/`MI` label flips with unit. The prototype's detail row hardcodes `" km "` regardless of unit — that's a bug; we use the converted label. |
| **Duration** | `finish − start`; `mm = max(1, round(elapsed/60))`, rendered `{h}h {m}min` at ≥60 else `{m}min`. |
| **Muscle split** | Group by muscle, weight by each muscle's share of session volume, `round` to percent (override #3). Palette cycles `[accent, warmup, drop, positive]`. |
| **Rest label** | `0 → "Off"`, else `{m}min {s}s` / `{m}min` / `{s}s`. Cycle `[0,30,45,60,90,120,180]`; if the stored value is off-list, `indexOf` returns −1 and the next tap lands on `Off` — preserve, and clamp the DataStore `restDefault` to the list. |
| **Chart data** | `n = 13/12/10` for `3M`/`1Y`/`All`; labels `W{i+1}` every 3rd / `JFMAMJJASOND[i]` / `Q{i/2+1}` every 2nd. `base = 6` (Hours) or `9000` (Volume); `v = base × (0.55 + 0.45×|sin(i×1.7 + (range=='1Y' ? 0.6 : 0.2))|) × (range=='All' ? 1 + i×0.06 : 1)`; `pct = round(v/max × 100)`; last bar accent, rest `chartBarIdle`. `[ASSUMPTION]` illustrative, not analytics. |
| **RPE color** | `≥9.5 → statusFailure`, `≥8 → statusWarmup`, else `textPrimary`. |
| **Picker initials** | strip non-`[A-Za-z ]`, take first letter of the first two words: `Bench Press (Barbell) → BP`, `Push Up → PU`. |
| **Profile stats** | Derived: workout count, `Σ duration` as hours, `Σ personalRecords` (override #4). |

---

## 12. Step 11 — Persistence

**Room** (`data/local/`) — `HevyDatabase` v1: `ExerciseEntity`, `RoutineEntity`, `RoutineExerciseEntity` (ordered join), `WorkoutEntity`, `WorkoutExerciseEntity`, `WorkoutSetEntity`, `ActiveSessionEntity` (single row, JSON). DAOs return `Flow`. Weights in kg; enums via `TypeConverters`.

**`SeedData.kt`** — prototype fixtures verbatim, inserted from `RoomDatabase.Callback.onCreate` on a background dispatcher:

- **28 exercises**, `id → (name, muscle, internalType)`: 1 Bench Press (Barbell)/Chest/weights · 2 Incline Dumbbell Press/Chest · 3 Cable Fly/Chest · 4 Push Up/Chest/**bodyweight** · 5 Pull Up/Lats/bodyweight · 6 Lat Pulldown (Cable)/Lats · 7 Barbell Row/Upper Back · 8 Seated Cable Row/Upper Back · 9 Face Pull/**Traps** · 10 Deadlift (Barbell)/**Lower Back** · 11 Romanian Deadlift/Hamstrings · 12 Back Squat (Barbell)/Quadriceps · 13 Leg Press/Quadriceps · 14 Leg Extension/Quadriceps · 15 Walking Lunge/**Glutes** · 16 Hip Thrust/Glutes · 17 Standing Calf Raise/Calves · 18 Overhead Press (Barbell)/Shoulders · 19 Lateral Raise (Dumbbell)/Shoulders · 20 Barbell Curl/Biceps · 21 Hammer Curl/Biceps · 22 Triceps Rope Pushdown/Triceps · 23 Skull Crusher/Triceps · 24 Plank/Abdominals/**duration** · 25 Hanging Leg Raise/Abdominals/**bodyweight** · 26 Running (Outdoor)/Cardio/**distance** · 27 Rowing Machine/Cardio/distance · 28 Farmers Walk/Full Body/**weightdistance**.
- **4 routines**: `r1 Push A [1,18,2,19,22]` · `r2 Pull A [5,7,8,21,9]` · `r3 Leg Day [12,11,13,17]` · `r4 Zone 2 + Core [26,24,25]`. Routines store exercise ids only; sets are materialized as 3 empty sets when started/edited.
- **3 workouts** with full set data, descriptions, photo captions, and splits: `w1 Evening Push` (Wed Aug 19 2026 6:42pm, 1h 14min, 8420, 2 PRs — bench 80×8@7 / 85×6@8 / 92.5×4@9.5 **PR** / 85×6@9; incline DB 30×10 / 32.5×9 **PR** / 32.5×7@10; cable fly 20×14 / 22.5×12 / 22.5×11; pushdown 30×15 / 32.5×12 / 32.5×10 **F**), `w2 Leg Day` (Mon Aug 17 2026 7:05am, 1h 32min, 12960, 1 PR — squat 100×6 / 110×5 / 120×3 **PR** / 110×5; RDL 90×8 / 95×8 / 95×7; leg press 180×12 / 200×10 / 200×9 **D**; calf 60×16 / 60×14 / 60×12), `w3 Zone 2 + Core` (Sat Aug 15 2026 8:12am, 52min, 1240, 0 PRs — run `6.40 / 38:20`; plank `2:00` / `2:00` / `1:30` **F**; hanging leg raise 14 / 12 / 10).
- Stored `volume` and `prs` on seeded workouts are the fixtures' own values; live sessions compute theirs per §11.

**DataStore** (`data/prefs/`) — `WeightUnit` (kg), start tab (home), `restDefault` (90, clamped to the cycle list), `showPRBadges` (true). These are the prototype's four exposed editor props.

**Sync** — `SyncRepository` interface; `MockSyncRepository` emits `Pending → Syncing → SyncedJustNow` on the prototype's 1.8 s delay, with a re-entrancy guard. Named and documented as a mock; no backend is implied (contract §12).

Screens are built against the repository interfaces from step 3 onward, so wiring Room in at step 11 is a constructor swap in `AppContainer`, not a rewrite.

---

## 13. Corrections to the prose specs

Recorded here so they are not "rediscovered" mid-implementation. Sources: `.claude/spec/*.md` vs. the extracted bundle.

**Behavioral**
1. `navigation.md` §8/§11 "Discard → Workout" does not match the prototype (`tab:'home'`). Resolved by override #2 — we implement Workout deliberately, not accidentally.
2. Picker return-target is a genuine prototype bug (`'draft'` vs `'routine'`) producing a dead screen. Fixed structurally — §9.
3. **Rep-range toggle exists only in the Routine Editor.** `ui-spec.md` §13 implies it is general; in Active Workout the `labelB` header is a plain `div`.
4. **Remove-set (`✕`) exists only in the Routine Editor; done-toggle (`✓`) only in Active.** Same grid column, different control. `ui-spec.md` §17 lists "Remove Set" unscoped.
5. **Active Workout has no note field**; the Routine Editor does, though `mkItem` always creates `note`.
6. Prototype volume ignores completion and type — overridden (#1).
7. `createCustom` with an empty name is a **silent no-op**, not a disabled button; the button stays clickable and only recolors. We disable it properly.
8. Replace mode consumes only `picked[0]` despite multi-select staying on.
9. `cancelRoutine` backs both "Cancel" and "Discard Routine" identically and does not set `tab`; `saveRoutine` does set `tab:'workout'`.
10. `2 SESSIONS PENDING UPLOAD` is a hardcoded literal unrelated to `history.length` (which is 3). Only the *syncing* label uses the real count.
11. `TYPES` unit strings hardcode `KG` and never react to `unit='lb'` — a prototype inconsistency we preserve (the strings are illustrative examples, not live data).
12. Detail distance rows hardcode `' km '` while the header label flips to `MI` — bug, fixed in §11.
13. Muscle split has no dedupe and ignores volume — overridden (#3).

**Tokens / values**
14. `menuSurface #20252C` does not exist in the bundle; menus use `#22272F`.
15. `design-system.md` and `ui-spec.md` disagree on `textSecondary`; both `#AEB4BF` and `#CFD4DC` are real, for different roles.
16. Missing from the docs and used in the bundle: `#DFE3E9`, `#98A0AB`, `#2A3038`, `#1C2027`, `#171A20`, `rgba(255,106,61,.32)`, `rgba(255,255,255,.05/.10/.20/.50)`, `rgba(255,95,86,.30)`, `rgba(11,13,16,.93)`, `rgba(0,0,0,.60)`. All added in §6.
17. `accentShadow` is `rgba(255,106,61,.8)`, not `.5`. `.5` is the picker's selected border.
18. `design-system.md` §14's icon guidance describes icons that do not exist — §7.
19. `ui-spec.md` §3.4 lists `spin` and `rise` keyframes as motion; both are **defined and never applied**. The prototype has zero animation. Compose should likewise use only immediate state changes plus whatever ripple Material provides.
20. Bottom-nav marks differ in size per tab (18×14 / 20×8 / 17×17) — `ui-spec.md` §5 omits this.
21. IBM Plex Mono ships only weights 400/500/600; `design-system.md`'s `metric: 600–700` is unachievable. Mono never goes above 600.
22. The picker's search field is inside the sticky header and scrolls with it.

---

## 14. Steps 12–13 — Tests and visual pass

**Unit** (`app/src/test/`) — `UnitConverter` round-trips and rounding; `VolumeCalculator` (completed-only, type-filtered); `OneRepMax` incl. the convert-before-multiply ordering; timer formatting across 59 s / 60 s / 59 min / 60 min boundaries; `restLabel` for all seven cycle values plus the off-list −1 case; `SetStatus` cycle `n→W→F→D→n`; **untagged-set renumbering** (a W in the middle must not consume a number); `fieldSchema` for all 5 internal types × 2 units × repRange; routine add/remove/reorder; picker add vs. replace-at-index; `MuscleSplitCalculator` dedupe + sum-to-100; `ChartDataGenerator` determinism for all 6 metric×range combos. `TimeSource` injection means no test sleeps. Room DAO tests on an in-memory database.

**UI** (`app/src/androidTest/`) — the `navigation.md` §14 checklist: every root tab; tabs do not stack; Detail → back → History; New Routine → Save → Workout; picker returns to its exact parent **from the Routine Editor** (the bug in §13.2 — this test is the regression guard); replace hits the remembered index; New Exercise → picker with the new exercise pre-selected; Finish → History with a new record; Discard → Workout with no record; profile metric/range switching; set completion updates the volume counter.

**Visual regression** — `@Preview(widthDp = 390, heightDp = 844)` for every screen and every meaningful state (empty set table, completed set, all four set-status badges, selected picker rows, open overflow menu, syncing card, rep-range header, disabled Create). Then the `implementation-contract.md` §21 loop: run on device, capture at the prototype aspect, compare side by side against the extracted markup, fix the largest mismatch first. Close with `ui-spec.md` §21's 18-point checklist per screen.

---

## 15. Verification

```bash
./gradlew :app:assembleDebug             # compiles
./gradlew :app:testDebugUnitTest         # calculations, state machines, DAOs
./gradlew :app:connectedDebugAndroidTest # navigation + interaction flows on a device
./gradlew :app:installDebug
```

Then walk `ui-spec.md` §17's interaction matrix by hand: every root tab; history detail; start empty and start routine; set-badge cycling through all four states with renumbering; rest-timer cycling through all seven values; rep-range toggle (editor only); add/remove set; add/remove/reorder/replace exercise; custom-exercise creation with an empty name and with a name; finish; discard; kg↔lb switch across all five field schemas; profile metric/range; sync. Confirm process-death recovery with "Don't keep activities" enabled mid-session.

**Done means** (CLAUDE.md acceptance + contract §24): compiles, tests pass, navigation and state transitions match the matrix, hierarchy/color/type/spacing/radii match the prototype, tokens are used rather than literals, accessibility semantics exist on every icon-only and stateful control, nothing unrelated regressed, and every deviation is called out explicitly.

---

## 16. Explicit assumptions and limitations

- `[PRODUCT OVERRIDE] ×4` — volume, discard destination, muscle split, derived stats (§1). Each commented at its implementation site.
- `[DEVIATION]` — the picker's `draft`/`routine` dead-screen bug is fixed structurally (§9).
- `[PROTOTYPE LIMITATION]` — Workout Detail's `Edit` and `Edit Workout Session` have no click handlers in the bundle. They render, and do nothing.
- `[PROTOTYPE LIMITATION]` — cloud sync is simulated end-to-end. No backend is implied.
- `[ASSUMPTION]` — history photo strips are CSS stripe placeholders; the prototype carries no image data.
- `[ASSUMPTION]` — profile chart bars are generated illustration, not analytics.
- `[ASSUMPTION]` — the rest timer is a selection control only; no countdown fires on set completion (`ui-spec.md` §14 calls a countdown an enhancement, not proven behavior).
- `[ASSUMPTION]` — `Duration & Weight` collapses to the `duration` field schema (its weight field is dropped), because that is what the bundle's `typeMap` does.
- `[ASSUMPTION]` — the 390×844 phone frame, 46px shell radius, and faux `9:41` status bar are presentation chrome and are not reproduced.
