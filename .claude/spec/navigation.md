# Navigation Specification — Workout Tracker

## 1. Navigation model

The application has two navigation layers.

### Root layer

Three persistent destinations:
- History
- Workout
- Profile

### Secondary layer

One of:
- Workout Detail
- Routine Editor
- Active Workout
- Exercise Picker
- New Exercise

When a secondary screen is active:
- root bottom navigation is hidden
- a secondary top bar is shown
- system Back returns to the correct parent
- root tab state remains available underneath the secondary flow

## 2. State machine

```text
ROOT
 ├── History
 │    └── Workout Detail
 │          └── back → History
 │
 ├── Workout
 │    ├── Routine Editor
 │    │     ├── Exercise Picker
 │    │     │     └── New Exercise
 │    │     └── save → Workout
 │    │
 │    ├── Active Workout
 │    │     ├── Exercise Picker
 │    │     │     └── New Exercise
 │    │     ├── finish → History
 │    │     └── discard → Workout
 │    │
 │    └── root
 │
 └── Profile
      └── root
```

## 3. Root destinations

### History

Route concept:
`history`

Entry:
- app launch when `startTab = home`
- bottom navigation History
- finishing a workout

Back:
- from root History, use default Android behavior
- do not push another History copy onto the stack when switching root tabs

### Workout

Route concept:
`workout`

Entry:
- bottom navigation Workout

Back:
- root behavior

### Profile

Route concept:
`profile`

Entry:
- app launch if profile is selected
- bottom navigation Profile

Back:
- root behavior

## 4. Workout Detail

Route concept:
`workout/{workoutId}`

Entry:
- tap History card detail action

Required argument:
- workout/session identifier

Back:
- History

Do not store the entire workout payload inside navigation arguments. Use an ID and a shared/local repository.

## 5. Routine Editor

Route concepts:
- `routine/new`
- `routine/{routineId}/edit`

Entry:
- Workout → New Routine
- Workout → Edit routine

State:
- local draft
- changes are not persisted until Save

Back behavior:
- Cancel/back discards unsaved draft unless there is a later product requirement for confirmation

Save:
- validates/normalizes routine name
- persists routine
- returns to Workout

## 6. Exercise Picker

Two modes:

### Add mode

Parent:
- Routine Editor or Active Workout

Action:
- Add Exercise

Picker:
- multi-select
- confirm adds selected exercises

### Replace mode

Parent:
- Active Workout or Routine Editor
- a specific exercise index is remembered

Picker:
- select one or more only if replacement UX supports that
- confirmed exercise replaces the remembered exercise

Navigation state should include:
- parent destination
- picker mode
- replacement index if applicable

## 7. New Exercise

Route concept:
`exercise/new`

Entry:
- Exercise Picker → Create

State:
- local custom exercise draft

Back:
- Exercise Picker without saving

Create:
- validate required name
- add custom exercise to exercise library
- select the new exercise in the originating picker
- return to picker

Do not return to Workout directly.

## 8. Active Workout

Route concept:
`workout/active/{sessionId}`

Entry:
- Workout → Start Empty Workout
- Workout → Start Routine

State:
- active workout state must survive recomposition
- timer runs while screen/session is active
- exercise ordering and set edits are local mutable session state
- production implementation should persist enough state to recover after process recreation

Back:
- show/use discard behavior rather than silently losing the active workout

Finish:
1. stop timer
2. calculate summary
3. persist completed workout
4. navigate to History
5. remove the active session from the navigation stack

Discard:
1. abandon active session
2. remove active session state
3. return to Workout

## 9. Root tab behavior

Selecting a root tab should:
- select that tab
- clear any open secondary screen if selection occurs from the root shell
- preserve existing root state where appropriate

Do not stack:
`History → Workout → Profile → History`

Instead use a single root destination/state.

## 10. System Back rules

Priority:
1. If a modal/menu is open, close it.
2. If a picker is open, return to its parent.
3. If a custom exercise form is open, return to picker.
4. If a routine editor is open, cancel/discard draft.
5. If active workout is open, protect against accidental loss.
6. If workout detail is open, return to History.
7. Otherwise defer to root/system behavior.

## 11. Event-to-navigation table

| User event | From | To |
|---|---|---|
| Tap History | any root | History |
| Tap Workout | any root | Workout |
| Tap Profile | any root | Profile |
| History detail | History | Workout Detail |
| New Routine | Workout | Routine Editor |
| Edit Routine | Workout | Routine Editor |
| Start Empty | Workout | Active Workout |
| Start Routine | Workout | Active Workout |
| Add Exercise | Routine Editor | Picker |
| Add Exercise | Active Workout | Picker |
| Replace Exercise | Routine/Active | Picker(replace) |
| Create Exercise | Picker | New Exercise |
| Create Custom | New Exercise | Picker |
| Confirm Add | Picker(add) | parent |
| Confirm Replace | Picker(replace) | parent |
| Save Routine | Routine Editor | Workout |
| Finish Workout | Active Workout | History |
| Discard Workout | Active Workout | Workout |
| Back Detail | Detail | History |
| Back Picker | Picker | parent |
| Back Custom | New Exercise | Picker |

## 12. Navigation architecture recommendation

For Jetpack Compose:
- single-activity
- Navigation Compose
- root tabs represented as stable root destinations or a root state holder
- secondary destinations on the navigation stack
- ViewModels scoped to screen/flow where appropriate

Avoid putting business logic directly in composable navigation callbacks.

Suggested destination model:

```kotlin
sealed interface AppDestination {
    data object History : AppDestination
    data object Workout : AppDestination
    data object Profile : AppDestination
    data class WorkoutDetail(val workoutId: String) : AppDestination
    data class RoutineEditor(val routineId: String?) : AppDestination
    data class ActiveWorkout(val sessionId: String) : AppDestination
    data class ExercisePicker(
        val mode: PickerMode,
        val replacementIndex: Int? = null
    ) : AppDestination
    data object NewExercise : AppDestination
}
```

The exact Kotlin navigation representation can differ, but the user-visible flow must remain equivalent.

## 13. Navigation persistence expectations

Root:
- selected tab may be restored across process recreation

Routine editor:
- draft should be recoverable if practical

Active workout:
- highest priority for state recovery
- timer should derive from timestamps rather than only an incrementing UI counter
- unsaved session data should be persisted sufficiently to avoid accidental loss

## 14. Navigation acceptance

Test:
- [ ] every root tab works
- [ ] root tabs do not stack infinitely
- [ ] Detail returns to History
- [ ] New Routine returns to Workout after save
- [ ] Picker returns to its exact parent
- [ ] Replace remembers target exercise
- [ ] New Exercise returns to Picker
- [ ] custom exercise becomes selectable
- [ ] Finish returns to History
- [ ] Discard returns to Workout
- [ ] system Back does not silently delete workout data
