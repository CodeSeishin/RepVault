# UI Specification — Workout Tracker Prototype

## 1. Source and scope

This specification is reverse-engineered from the supplied bundled HTML prototype.

Important: the uploaded file is a Claude-style bundled artifact. The outer HTML is primarily a runtime/unpacking wrapper. The meaningful application is embedded in its page template and `DCLogic` component state. The specification below describes the embedded app rather than the bundler machinery.

Prototype preview intent:
- phone-oriented interface
- 390 × 844 phone viewport inside the prototype presentation
- dark theme
- workout tracking use case

The prototype exposes editable behavior inputs for:
- unit: kg / lb
- start tab: home / workout / profile
- default rest: 0–300 s, 15 s step, default 90 s
- show PR badges

## 2. Product model

The app is a workout tracker centered around three root tabs:

| Root tab | Purpose |
|---|---|
| History | Review completed workout sessions |
| Workout | Start a workout or manage routines |
| Profile | Review training stats and sync state |

Secondary screens are overlays/states inside the same phone shell:

| Screen | Trigger | Exit |
|---|---|---|
| Workout Detail | history detail action | Back |
| Routine Editor | New Routine / Edit | Cancel / Save |
| Active Workout | Start Empty / Start Routine | Finish / Discard |
| Exercise Picker | Add Exercise / Replace | Cancel / Confirm |
| New Exercise | Create from picker | Back / Create |

## 3. Global visual system

### 3.1 Colors

| Token | Value | Use |
|---|---|---|
| appBackground | `#07080a` | outer prototype background |
| appSurface | `#0b0d10` | phone/app surface |
| navSurface | `#0e1115` | bottom navigation |
| inputSurface | `#101317` | text inputs, charts |
| cardSurface | `#15181d` | cards |
| controlSurface | `#1e2329` | buttons, controls |
| elevatedSurface | `#22272f` | menus / selected controls |
| textPrimary | `#eef1f5` | primary text |
| textSecondary | `#aeb4bf` | descriptions |
| textTertiary | `#8b929d` | secondary metadata |
| textMuted | `#767d88` | labels / metadata |
| textDim | `#6b7280` | section labels |
| textVeryDim | `#5c636d` | table/chart labels |
| accent | `#ff6a3d` | primary action + active state |
| accentLight | `#ff8a63` | emphasized secondary accent |
| warning | `#ffc857` | PRs / gold status |
| error | `#ff5f56` | failure/destructive |
| info | `#5aa9ff` | D/de-load status |
| success | `#7ad1a5` | positive split color |

Prototype also uses low-opacity white borders such as:
- `rgba(255,255,255,.06)`
- `rgba(255,255,255,.07)`
- `rgba(255,255,255,.08)`
- `rgba(255,255,255,.09)`
- `rgba(255,255,255,.12)`

Accent translucent surfaces include approximately:
- `rgba(255,106,61,.10)`
- `rgba(255,106,61,.14)`
- `rgba(255,106,61,.35)`
- `rgba(255,106,61,.50)`

### 3.2 Typography

Primary family:
- Barlow
- weights observed: 400, 500, 600, 700, 800

Monospace family:
- IBM Plex Mono
- used mainly for metrics, labels, timestamps, table values, set numbers, RPE, tabs

Important observed scales:
- major page title: 27 px / 800
- detail title: 25 px / 800
- profile name: 21 px / 700
- workout card title: 18 px / 700
- routine title: 16.5 px / 700
- exercise title: 15 px / 600
- body text: 13–13.5 px
- metadata: about 10–12 px
- metric labels: about 9–10 px
- compact monospace metric values: about 15–24 px

Use Android `sp` equivalents with a central typography definition. Exact optical sizing may require a small visual adjustment after rendering.

### 3.3 Shape

Observed radius system:
- phone shell: 46 px
- large cards: 16–18 px
- metric cards: 13–14 px
- standard buttons: 11–14 px
- inputs: 11–13 px
- chips: 999 px
- small control: 7–9 px

### 3.4 Motion

Global CSS prototype defines:
- `spin`
- `rise`

The core interaction model relies more on immediate state changes than elaborate animation.

Android implementation should use subtle state transitions only; do not introduce Material motion that changes the prototype feel.

## 4. App shell

### Device shell in prototype

Prototype presentation:
- 390 × 844 px
- dark `#0b0d10`
- 46 px outer corner radius
- 1 px translucent white border
- large dark shadow
- vertically stacked:
  1. faux status bar
  2. scrolling app content
  3. bottom navigation where applicable

The faux status bar shows:
- `9:41`
- a simple battery indicator

For Android production:
- use the real status bar/system UI
- maintain matching dark treatment and content spacing

### Content viewport

Typical horizontal content padding:
- 16 px body
- 16–20 px header
- 26 px horizontal padding in the faux status bar

The content scroll area is vertical with hidden scrollbar styling in the prototype.

## 5. Root navigation

Bottom navigation is shown only when there is no secondary screen.

Three tabs:
- HISTORY
- WORKOUT
- PROFILE

Each tab has:
- centered icon-like geometric mark
- label in IBM Plex Mono
- active state in `#ff6a3d`
- inactive state in `#5c636d`

Bottom bar:
- background `#0e1115`
- top border approximately `rgba(255,255,255,.08)`
- top/bottom padding approximately 8 / 22 px

### Root navigation behavior

Changing tab:
- changes root `tab`
- clears secondary `screen`
- clears open exercise menu

## 6. History screen

### Header

Sticky translucent header:
- dark blurred surface
- title `History`
- subtitle `128 WORKOUTS · 164 H TOTAL`
- circular `AP` avatar at right
- bottom divider

Title:
- Barlow 27 / 800

### History card

Background:
- `#15181d`

Border:
- 1 px low-opacity white

Radius:
- 18 px

Card sections:

1. Header row
   - title
   - timestamp
   - `···` detail action

2. Description
   - muted 13.5 px Barlow
   - about 1.45 line height

3. Summary metrics
   - TIME
   - VOLUME
   - PRs
   - 3 equal columns

4. Optional photo strip
   - horizontal scroll
   - card 148 × 112 px
   - 12 px radius
   - prototype uses placeholder patterned backgrounds because no real image data exists

5. Exercise preview
   - inner darker card
   - each preview row has small count tile plus exercise name
   - final orange detail action

### Prototype examples

History contains:
- `Evening Push`
- `Leg Day`
- `Zone 2 + Core`

The prototype's current sample data:
- Evening Push: 1h 14min, 8420 kg, 2 PRs
- Leg Day: 1h 32min, 12960 kg, 1 PR
- Zone 2 + Core: 52min, 1240 kg-equivalent displayed volume, 0 PRs

The exact sample numbers are fixture data, not production requirements.

## 7. Workout screen

Header:
- sticky
- title `Workout`

Primary CTA:
- `Start Empty Workout`
- orange fill
- dark text
- approximately 14 px radius
- strong orange shadow

Routine section:
- `ROUTINES` mono label
- `+ New Routine` secondary button
- stacked routine cards

Routine card:
- name
- exercise list summarized with ` · `
- `Edit`
- full-width `Start Routine` outline/accent button

Prototype routines:
- Push A
- Pull A
- Leg Day
- Zone 2 + Core

## 8. Workout Detail screen

Top bar:
- Back
- centered `Workout`
- Edit

Body:
- timestamp
- large title
- description

Four metrics in 2×2 grid:
- Duration
- Volume
- Sets
- Records

Muscle Split card:
- section label
- each muscle shown as:
  - name
  - horizontal bar
  - percentage
- palette cycles:
  - orange
  - gold
  - blue
  - green

Exercise detail cards:
- exercise name
- muscle
- table header
- each set row:
  - set status badge
  - value
  - 1RM / PR metadata

For weight exercises:
- estimated 1RM uses approximately `weight × (1 + reps / 30)`

Bottom:
- `Edit Workout Session` button

The edit action is visually present in the prototype but does not have a wired implementation in the current prototype logic. Preserve the visual affordance but do not invent functionality beyond the source.

## 9. Routine editor

Top bar:
- Cancel
- `Create Routine` or `Edit Routine`
- Save

Body:
- routine name input
- exercise cards
- `+ Add Exercise`
- `Discard Routine` when applicable

Exercise card:
- exercise name
- muscle
- overflow menu
- rest timer control
- set table
- add-set button

Set table columns:
- SET
- weight/distance/etc.
- reps/time
- RPE
- action

The set badge cycle:
- normal numbered set
- W
- F
- D
- back to normal numbered set

Routine save:
- trims name
- falls back to `New Routine` if empty
- stores ordered exercise list
- returns to Workout tab

Discard:
- leaves editor without saving

## 10. Active Workout screen

Top bar:
- current routine/workout name in compact uppercase mono
- ticking timer
- Finish button

Summary:
- Volume
- completed Sets
- Exercises

Each exercise:
- accent exercise name
- muscle
- overflow menu
- rest timer
- set input table

Actions:
- Move up
- Move down
- Replace exercise
- Remove exercise
- + Add Set
- + Add Exercise
- Discard Workout

### Live timer

Prototype updates elapsed seconds every second while active.

Display:
- `m:ss` below one hour
- `h:mm:ss` once hours are present

### Completed set

Clicking check toggles:
- done background = accent
- done foreground = dark
- field background = accent translucent

### Finish

Finish computes:
- set count
- volume from weight × reps
- duration
- basic muscle split from the active exercise list

It inserts the resulting workout at the top of History and navigates to History.

## 11. Exercise picker

Top bar:
- Cancel
- `Add Exercise`
- Create

Search field:
- full-width
- dark card background
- 11 px radius

Exercise row:
- 34 px initials tile
- exercise name
- muscle metadata
- 22 px selection circle

Selection:
- selected background uses translucent accent
- selected border uses accent
- check becomes `✓`

Bottom:
- confirmation CTA appears only if at least one exercise is selected
- label is singular/plural based on count
- if replacing, label is `Replace Exercise`

Search matches:
- exercise name
- muscle name
- case-insensitive

Create from picker:
- opens New Exercise

## 12. New Exercise screen

Top bar:
- Back
- `New Exercise`
- Create

Fields:

### Name
- dark input
- 13 px radius
- 17 px Barlow
- Create action becomes accent only when name is non-empty

### Equipment chips
Options:
- None
- Barbell
- Dumbbell
- Kettlebell
- Machine
- Plate
- Resistance Band
- Suspension Band
- Other

### Primary muscle
20 options including:
- Abdominals
- Abductors
- Adductors
- Biceps
- Calves
- Cardio
- Chest
- Forearms
- Full Body
- Glutes
- Hamstrings
- Lats
- Lower Back
- Neck
- Quadriceps
- Shoulders
- Traps
- Triceps
- Upper Back
- Other

### Secondary muscle
Same list plus `None`

### Exercise type
Options:
- Weights & Reps — `REPS + KG`
- Bodyweight Reps — `REPS`
- Weighted Bodyweight — `REPS + KG`
- Assisted Bodyweight — `REPS − KG`
- Duration — `TIME`
- Duration & Weight — `KG + TIME`
- Distance & Duration — `TIME + KM`
- Weight & Distance — `KG + KM`

Each type row includes an example such as:
- Bench Press, Squat
- Pull Up, Sit Up
- Weighted Pull Up
- Assisted Pull Up
- Plank, Yoga, Stretching
- Weighted Plank, Wall Sit
- Running, Cycling, Rowing
- Farmers Walk, Suitcase Carry

Create maps the selected display type to the internal type used for input formatting.

## 13. Set input semantics

### Standard weights
Columns:
- SET
- KG or LB
- REPS
- RPE
- completion/remove action

### Duration
- SET
- TIME
- RPE

### Distance
- KM or MI
- TIME

### Bodyweight
- SET
- REPS

### Weight + distance
- KG/LB
- KM/MI

### Rep range
For applicable weight/bodyweight exercises:
- toggle `REPS` → `REP RANGE`
- second field accepts values such as `8-12`

## 14. Rest timer

Per-exercise rest duration:
- Off
- 30 s
- 45 s
- 60 s
- 90 s
- 120 s
- 180 s

Default:
- 90 s

The prototype currently exposes rest selection as a label/cycle control. A production Android implementation may add an actual countdown when a set is completed, but that would be an enhancement and should not be confused with behavior proven by the prototype.

## 15. Profile screen

Header:
- `Profile`

Identity:
- 62 px avatar
- `AP`
- `Arun Prakash`
- `@arun · SINCE MAR 2025`

Stats:
- 128 WORKOUTS
- 164 HOURS
- 41 PRs

Chart card:
- caption
- total
- Volume / Hours segmented controls
- vertical bar chart
- time range controls

Ranges:
- 3 months
- 1 year
- All time

The prototype generates deterministic illustrative chart data from the selected range/metric. Treat these bars as prototype visualization, not as a backend calculation specification.

Cloud sync:
- card
- `Cloud sync`
- sync status
- `Sync now`

Prototype state:
- starts with `2 SESSIONS PENDING UPLOAD`
- clicking sync changes to syncing
- after about 1.8 s shows `LAST SYNCED JUST NOW`

Do not implement a real backend from this prototype alone.

## 16. Data model inferred from prototype

Suggested production Kotlin models:

```kotlin
data class Exercise(
    val id: String,
    val name: String,
    val muscle: String,
    val type: ExerciseType,
    val isCustom: Boolean = false
)

enum class ExerciseType {
    WEIGHTS,
    BODYWEIGHT,
    DURATION,
    DISTANCE,
    WEIGHT_DISTANCE
}

data class WorkoutRoutine(
    val id: String,
    val name: String,
    val exerciseIds: List<String>
)

data class WorkoutSession(
    val id: String,
    val title: String,
    val startedAt: Instant,
    val durationSeconds: Long,
    val exercises: List<WorkoutExercise>,
    val description: String? = null,
    val personalRecords: Int = 0
)

data class WorkoutExercise(
    val exercise: Exercise,
    val sets: List<WorkoutSet>,
    val restSeconds: Int = 90,
    val repRangeEnabled: Boolean = false,
    val note: String = ""
)

data class WorkoutSet(
    val status: SetStatus = SetStatus.NORMAL,
    val valueA: String = "",
    val valueB: String = "",
    val rpe: String = "",
    val completed: Boolean = false
)

enum class SetStatus { NORMAL, WARMUP, FAILURE, DROP }

enum class WeightUnit { KG, LB }
```

These are implementation recommendations derived from the prototype state model, not a requirement to mirror JavaScript classes.

## 17. Prototype interaction matrix

| Action | Result |
|---|---|
| Tap History | show History root |
| Tap Workout | show Workout root |
| Tap Profile | show Profile root |
| Tap history detail | open Workout Detail |
| Back from detail | return to root |
| Start Empty Workout | active session `Quick Workout` |
| Start Routine | active session populated from routine |
| Finish | create History record |
| Discard Workout | leave session without history record |
| New Routine | empty Routine Editor |
| Edit routine | populated Routine Editor |
| Save routine | store routine and return to Workout |
| Add Exercise | picker |
| Replace Exercise | picker configured for replacement |
| Select exercise | toggle selection |
| Confirm | add/replace exercise |
| Create from picker | New Exercise |
| Create custom exercise | add to library + selected |
| Toggle set badge | cycle Normal/W/F/D |
| Toggle rep range | change applicable reps field label |
| Add Set | append new set |
| Remove Set | delete selected set |
| Rest timer control | cycle rest duration |
| Overflow exercise | open menu |
| Move up/down | reorder exercise |
| Remove exercise | delete exercise |
| Profile metric | update chart mode |
| Profile range | update chart range |
| Sync now | simulated sync state |

## 18. Screens that are visually present but partially unwired

The prototype displays:
- Edit on Workout Detail
- Edit Workout Session

Their underlying logic is not implemented in the supplied prototype state handlers.

Android implementation should:
- preserve their appearance
- either implement a coherent edit flow later
- or keep them disabled/unavailable only if product requirements explicitly say so

Do not infer a complete edit-history feature from the presence of the button alone.

## 19. Sample exercise library

The prototype library includes these 28 exercises:

1. Bench Press (Barbell)
2. Incline Dumbbell Press
3. Cable Fly
4. Push Up
5. Pull Up
6. Lat Pulldown (Cable)
7. Barbell Row
8. Seated Cable Row
9. Face Pull
10. Deadlift (Barbell)
11. Romanian Deadlift
12. Back Squat (Barbell)
13. Leg Press
14. Leg Extension
15. Walking Lunge
16. Hip Thrust
17. Standing Calf Raise
18. Overhead Press (Barbell)
19. Lateral Raise (Dumbbell)
20. Barbell Curl
21. Hammer Curl
22. Triceps Rope Pushdown
23. Skull Crusher
24. Plank
25. Hanging Leg Raise
26. Running (Outdoor)
27. Rowing Machine
28. Farmers Walk

This list is prototype seed data and can be replaced by production data without changing the UI model.

## 20. Android component mapping

Recommended Compose component structure:

```text
App
├── AppTheme
├── AppRoot
│   ├── RootScaffold
│   │   ├── TopBar
│   │   ├── RootContent
│   │   └── BottomNavigation
│   └── SecondaryScreenHost
│
├── HistoryScreen
│   ├── HistoryHeader
│   ├── WorkoutHistoryCard
│   ├── WorkoutPhotoStrip
│   └── ExercisePreview
│
├── WorkoutScreen
│   ├── StartWorkoutButton
│   ├── RoutineSection
│   └── RoutineCard
│
├── WorkoutDetailScreen
│   ├── SecondaryTopBar
│   ├── WorkoutSummaryGrid
│   ├── MuscleSplitCard
│   └── WorkoutExerciseDetailCard
│
├── RoutineEditorScreen
│   ├── RoutineEditorTopBar
│   ├── RoutineNameField
│   ├── RoutineExerciseCard
│   └── ExerciseSetTable
│
├── ActiveWorkoutScreen
│   ├── ActiveWorkoutTopBar
│   ├── ActiveSummary
│   ├── ActiveExerciseCard
│   └── SetInputRow
│
├── ExercisePickerScreen
│   ├── ExercisePickerTopBar
│   ├── ExerciseSearchField
│   ├── ExercisePickerRow
│   └── PickerConfirmButton
│
├── NewExerciseScreen
│   ├── NewExerciseTopBar
│   ├── ExerciseNameField
│   ├── ChoiceChipGroup
│   └── ExerciseTypeOption
│
└── ProfileScreen
    ├── ProfileHeader
    ├── ProfileStatCard
    ├── TrainingChartCard
    └── CloudSyncCard
```

## 21. Visual QA checklist

For each implemented screen compare against the prototype:

- [ ] correct dark background hierarchy
- [ ] page title size/weight
- [ ] metadata font uses IBM Plex Mono
- [ ] accent orange is consistent
- [ ] card radius matches
- [ ] border opacity is subtle
- [ ] horizontal padding is consistent
- [ ] controls remain dense rather than oversized Material defaults
- [ ] sticky headers behave correctly
- [ ] bottom navigation is only on root screens
- [ ] secondary screens have their own top bar
- [ ] keyboard does not obscure form inputs
- [ ] scrolling behavior is preserved
- [ ] multi-select state is visually clear
- [ ] set statuses have distinct visual states
- [ ] completed sets visibly change
- [ ] timer remains live
- [ ] chart controls match the selected state
- [ ] no unintended default Material elevation/shadows appear

## 22. Implementation assumptions

These must remain explicit rather than silently becoming product requirements:

1. The prototype's cloud sync is simulated.
2. The prototype's chart data is generated locally for visualization.
3. The prototype's photo blocks are placeholders rather than actual image assets.
4. Workout-detail editing is visually represented but not implemented in the supplied logic.
5. The prototype seed data can be replaced by a real persistence/backend layer.
6. Android system UI replaces the prototype's fake status bar.

## 23. Definition of done

A feature is complete only when:
- the corresponding screen visually matches the prototype
- the state transitions match the interaction matrix
- no unrelated screens regress
- the design tokens are reused
- important state changes have tests
- Android back behavior is correct
- unit changes remain centralized
- the implementation does not introduce unsupported business behavior
