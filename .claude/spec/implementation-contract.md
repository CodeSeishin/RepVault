# Implementation Contract — Workout Tracker

## 1. Purpose

This document defines the non-negotiable engineering and product-interpretation rules for implementing the Android version of the workout-tracker prototype.

Priority order:
1. Explicit product requirement from the user
2. Prototype behavior and visuals
3. `ui-spec.md`
4. `design-system.md`
5. `navigation.md`
6. Existing project architecture conventions

When documents disagree, report the conflict and use the higher-priority source.

## 2. Prototype fidelity

The supplied HTML prototype is the visual and interaction reference.

Claude Code must:
- inspect the prototype before making major UI changes
- preserve information hierarchy
- preserve screen density
- preserve major interactions
- preserve state names/semantics
- preserve navigation flow
- preserve dark visual language

Do not:
- redesign the app
- "modernize" it into generic Material 3
- enlarge controls unnecessarily
- introduce bottom sheets where the prototype has inline controls
- replace compact cards with large Material surfaces
- change the orange accent
- change typography without explicit reason

## 3. Android adaptation

It is correct to adapt:
- pixels → dp/sp
- browser status bar → Android system UI
- HTML scroll → Compose scrolling
- CSS flex/grid → Compose Row/Column/Lazy layouts
- JavaScript state → Kotlin state/ViewModel
- CSS blur → an Android-appropriate equivalent only when it preserves appearance

It is not correct to adapt away:
- visual density
- color hierarchy
- card proportions
- navigation structure
- interaction semantics

## 4. Architecture

Default implementation:
- Kotlin
- Jetpack Compose
- Material 3 as infrastructure, not visual source
- ViewModel/state-holder pattern
- repository/data layer
- Navigation Compose
- Kotlin coroutines/Flow for observable state

Recommended layering:

```text
UI
  ↓
ViewModel / State Holder
  ↓
Use Cases / Domain Logic (when complexity warrants)
  ↓
Repository
  ↓
Local data / backend
```

Avoid:
- network calls from composables
- direct database access from composables
- singleton mutable UI state
- business calculations embedded inside visual components

## 5. State management

Model prototype state explicitly.

Examples:
- selected root tab
- current secondary destination
- active workout
- selected exercise IDs
- picker mode
- replacement index
- routine draft
- custom exercise draft
- profile chart metric/range
- sync state
- unit system

Prefer immutable state objects.

```kotlin
data class ScreenState(
    val isLoading: Boolean = false,
    val error: String? = null
)
```

Use event-driven state updates rather than arbitrary shared mutable fields.

## 6. Time and workout timer

Do not implement the production timer as:
`elapsedSeconds += 1` only.

Instead:
- store start timestamp
- derive elapsed duration from current time
- update UI once per second
- pause/resume semantics should be explicit if later added

This prevents timer drift and supports process recreation.

## 7. Unit conversion

Keep kg/lb conversion in one utility/domain layer.

Prototype conversion:
`lb ≈ kg × 2.205`

Do not scatter conversion formulas across composables.

Formatting rules:
- decide precision centrally
- use the selected unit consistently
- calculations should use a canonical internal unit

Recommended:
- store weights in kg
- convert only at the UI boundary

## 8. Exercise types

Use the prototype's exercise-type semantics to determine visible fields.

Do not make every exercise display:
`weight + reps + RPE`

Instead derive the field schema from exercise type.

Examples:
- Weights & Reps → weight + reps
- Bodyweight Reps → reps
- Duration → time
- Distance & Duration → distance + time
- Weight & Distance → weight + distance

## 9. Set-state rules

The prototype cycles:
`Normal → W → F → D → Normal`

Preserve:
- ordering
- letters
- status colors
- visual state
- accessibility semantics

Do not reinterpret W/F/D as arbitrary app statuses.

## 10. Calculations

### Volume

For weight-based sets:
`volume = weight × reps`

Aggregate across completed/relevant sets.

### Estimated 1RM

Prototype uses:
`1RM = weight × (1 + reps / 30)`

Treat this as the prototype's displayed estimate.

### Workout duration

`duration = finishTime - startTime`

### Muscle split

Prototype visualizes a percentage split over the exercises. The exact production calculation can evolve, but the UI structure should remain consistent.

Do not invent a sophisticated physiological weighting algorithm without a product requirement.

## 11. Persistence

The prototype uses in-memory sample state. Production Android should use persistent storage.

Suggested:
- Room for relational workout data
- DataStore for small app preferences such as unit selection

At minimum persist:
- routines
- exercises/custom exercises
- completed workouts
- workout sets
- profile preferences
- active workout recovery state where practical

## 12. Sync

The prototype's sync button is simulated.

Do not represent simulated sync as a real backend integration.

Until a real backend exists:
- use a repository abstraction
- keep sync state explicit
- make the mock implementation replaceable

Example abstraction:

```kotlin
interface SyncRepository {
    suspend fun sync(): SyncResult
}
```

## 13. Component reuse

Before creating a new composable:
1. search for an existing component
2. check `design-system.md`
3. reuse or extend an existing primitive

Likely reusable primitives:
- AppTopBar
- PrimaryButton
- SecondaryButton
- DarkCard
- MetricCard
- SectionLabel
- CompactChip
- NumericField
- SetStatusBadge
- ExerciseRow
- RoutineCard
- WorkoutSummaryGrid

Do not create screen-specific copies of the same visual primitive.

## 14. Hardcoded values

Avoid:
```kotlin
Color(0xFFFF6A3D)
```
inside arbitrary screen composables.

Prefer:
```kotlin
WorkoutTheme.colors.accent
```

Avoid scattered:
```kotlin
16.dp
18.dp
13.sp
```
when those values correspond to documented design tokens.

A local dimension can be used when genuinely screen-specific, but named tokens are preferred.

## 15. Material 3 rules

Material 3 may provide:
- navigation infrastructure
- semantics
- ripple/interaction behavior
- accessibility
- baseline components

But Material 3 defaults must not dictate:
- colors
- corner radii
- elevation
- typography
- component height
- spacing

The prototype wins.

## 16. Accessibility

Every interactive element needs:
- sensible touch target
- meaningful semantics
- content description if icon-only
- state description when state matters

Examples:
- set badge should announce "Set 2, warm-up"
- completed toggle should announce completed/not completed
- picker row should announce selected/not selected
- chart controls should announce current selection

Do not rely only on color to communicate state.

## 17. Error and empty states

Implement explicit states where the prototype has them.

Do not invent elaborate empty/error UX merely to fill space.

When a backend is introduced:
- loading state
- error state
- retry
- empty state
should preserve the prototype's compact visual language.

## 18. Forms

Routine and custom-exercise forms:
- validate at the ViewModel/state-holder layer
- keep input values in state
- prevent invalid Create/Save actions visually and semantically
- do not lose draft state due to recomposition

Keyboard:
- support IME actions appropriately
- ensure focused fields can scroll into view
- preserve dense layout

## 19. Workout safety

The app should never silently destroy an active workout.

For:
- Back
- navigation away
- discard
- configuration changes

protect the session state.

If a confirmation dialog is eventually required, keep it compact and consistent with the dark design.

## 20. Testing

Minimum coverage:

### Unit
- unit conversion
- volume calculation
- 1RM calculation
- timer duration formatting
- set status cycling
- exercise type field mapping
- routine add/remove/reorder
- picker add/replace behavior

### UI
- root navigation
- routine creation
- active workout set completion
- exercise picker
- custom exercise
- finish workout
- discard workout
- profile metric/range switching

### Regression
- visual comparison for each major screen

## 21. Visual QA workflow

For each screen:
1. Run the Android app.
2. Navigate to the corresponding state.
3. Capture screenshot at approximately the prototype viewport/aspect.
4. Compare side by side.
5. Correct largest visual mismatch first:
   - layout
   - spacing
   - typography
   - color
   - component size
   - border/radius
   - icon placement
6. Repeat.

Do not declare a screen done because the functionality works.

## 22. Change control

When asked to implement a feature:
- modify only necessary files
- do not refactor unrelated architecture unless required
- do not change established design tokens casually
- do not rename routes without checking `navigation.md`
- do not remove existing functionality to simplify implementation

Before completing a task, report:
- files changed
- behavior implemented
- tests run
- any known deviations from prototype

## 23. Handling ambiguity

If prototype behavior is ambiguous:
- prefer the most conservative interpretation
- preserve existing visual behavior
- mark the assumption in documentation
- do not silently invent a product rule

Use:
`[ASSUMPTION]`
for unresolved behavior.

Use:
`[PROTOTYPE LIMITATION]`
when a visual affordance exists without working underlying logic.

## 24. Definition of done

A task is complete only when:
- it compiles
- relevant tests pass
- navigation is correct
- state transitions are correct
- visual design matches the prototype
- documented design tokens are used
- accessibility semantics exist
- no unrelated behavior regressed
- any prototype limitation is explicitly identified

## 25. Claude Code working instructions

At the beginning of every implementation task:
1. Read `CLAUDE.md`
2. Read the relevant section of `docs/ui-spec.md`
3. Read `docs/design-system.md`
4. Read `docs/navigation.md` if navigation is involved
5. Read `docs/implementation-contract.md`
6. Inspect the prototype when visual behavior is relevant

Before writing code:
- identify reusable components
- identify state changes
- identify navigation events
- identify acceptance criteria

After writing code:
- compile/test
- inspect the result
- compare against the prototype
- fix discrepancies
- summarize deviations instead of hiding them
