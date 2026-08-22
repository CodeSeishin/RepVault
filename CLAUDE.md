# CLAUDE.md — Workout Tracker Android

## Project

This is an Android workout-tracking app whose UI/interaction source of truth is the supplied standalone Claude HTML prototype.

The prototype is a bundled artifact, not a normal hand-authored HTML file. Its actual application template and `DCLogic` state model are embedded inside the bundle. Treat the extracted application behavior as authoritative for this prototype.

Primary prototype capabilities:
- History of completed workouts
- Workout/routine management
- Profile/statistics
- Workout detail
- Routine creation/editing
- Live workout session with timer
- Exercise picker/search
- Custom exercise creation
- Set status cycling, RPE entry, rest timer selection, rep-range mode
- Unit handling for kg/lb
- Mock cloud-sync interaction

## Android implementation

Use:
- Kotlin
- Jetpack Compose
- Material 3 only where it does not change the visual design
- Navigation Compose
- ViewModel/state-holder architecture
- A persistent local data layer for real app implementation

Do not convert the HTML DOM literally into Android views. Reconstruct the same visual system and behavior using idiomatic Compose.

## Non-negotiable UI rule

The prototype is the visual source of truth.

Do not redesign:
- colors
- typography
- spacing
- card shapes
- navigation structure
- button hierarchy
- information density
- interaction patterns

Do not substitute generic Material components if they materially change the prototype appearance.

When the implementation and prototype disagree, preserve the prototype unless the product requirement explicitly overrides it.

## Source files

Expected project reference structure:

.claude/design/
  design.html

claude/spec/
  ui-spec.md
  design-system.md
  navigation.md
  implementation-contract.md

The original prototype should remain available to Claude Code for visual/behavioral reference.

## Target viewport

The prototype renders a phone frame at:
- 390 px wide
- 844 px high
- rounded outer frame
- approximately 46 px frame radius

The actual Android app should adapt to Android screen sizes while preserving the same content hierarchy and density. Do not hard-code the prototype frame size into the production UI.

## Design system

Primary background:
- `#0b0d10` app surface
- `#07080a` surrounding/background dark tone

Primary card:
- `#15181d`

Secondary surface:
- `#1e2329`
- `#22272f`

Input surface:
- `#101317`

Bottom navigation:
- `#0e1115`

Primary accent:
- `#ff6a3d`

Accent light:
- `#ff8a63`

Accent dark gradient endpoint:
- approximately `#b93a13` / `#c23f18`

Primary text:
- `#eef1f5`

Secondary text:
- `#aeb4bf`
- `#cfd4dc`
- `#dfe3e9`

Muted text:
- `#8b929d`
- `#767d88`
- `#6b7280`
- `#5c636d`

Status colors:
- PR / warning: `#ffc857`
- failure: `#ff5f56`
- informational / D tag: `#5aa9ff`
- positive: `#7ad1a5`

Fonts:
- Barlow for primary UI text
- IBM Plex Mono for metrics, labels, set tables, timestamps, and compact metadata

Use the bundled font assets from the prototype as the reference for the font family. Do not silently replace Barlow/IBM Plex Mono with Roboto unless the exact font files cannot be legally/technically shipped.

## Layout rules

Prototype conventions:
- horizontal screen padding commonly 16 px
- header side padding commonly 16–20 px
- content vertical gaps commonly 12–22 px
- cards have 13–18 px radii
- primary buttons have approximately 13–14 px radii
- small controls/chips use 7–11 px radii
- bottom navigation has a top divider and larger bottom padding
- top headers are sticky and use a translucent dark background with blur on the prototype
- scrolling content hides the scrollbar

In Compose, map these to `dp` values with an explicit design token layer rather than scattering literals.

## Navigation

Three root tabs:
1. History
2. Workout
3. Profile

Root navigation is visible only when no secondary screen is open.

Secondary states:
- Workout Detail
- Routine Editor
- Active Workout
- Exercise Picker
- New Exercise

Back behavior should return to the logical previous screen, not always to History.

## Core state model

The prototype's state includes concepts equivalent to:
- selected root tab
- selected history item
- profile chart range
- profile chart metric
- sync state
- exercise search query
- open exercise-menu key
- selected exercises
- picker target
- replacement index
- routine draft
- active workout
- workout elapsed seconds
- custom exercise draft

Preserve these concepts in the Android state model.

Do not copy the prototype's mutable JavaScript implementation literally. Model the same state explicitly with Kotlin data classes and immutable state updates.

## Workout behavior

Empty workout:
- `Start Empty Workout` opens a live session named `Quick Workout`.

Routine:
- `Start Routine` opens a live session populated from that routine.
- default newly-created exercise items contain 3 sets.
- default rest is 90 seconds unless configured otherwise.
- routine save returns to Workout and stores the routine.
- editing a routine uses the same editor.

Live session:
- timer increments every second while active.
- Finish creates a new History record and returns to History.
- Discard Workout exits without saving.
- Volume is calculated from weight × reps where applicable.
- Active summary shows volume, completed sets, and exercise count.

Set interactions:
- set badge cycles `1 → W → F → D → 1`
- `W` uses yellow/gold
- `F` uses red
- `D` uses blue
- normal numbered sets use muted grey
- completed set gets the accent-filled check control
- fields support weight/distance/time/reps depending on exercise type
- RPE is editable
- RPE color changes with high values
- add/remove sets are supported
- rest timer cycles through `Off, 30s, 45s, 1min, 1min 30s, 2min, 3min`
- for weights/bodyweight, reps header toggles to `REP RANGE`

Exercise menu:
- Move up
- Move down
- Replace exercise
- Remove exercise

## Exercise types

The prototype explicitly models:
- Weights & Reps
- Bodyweight Reps
- Weighted Bodyweight
- Assisted Bodyweight
- Duration
- Duration & Weight
- Distance & Duration
- Weight & Distance

Keep exercise-type metadata because it determines field labels and value formatting.

## Exercise picker

Features:
- search by exercise name or muscle
- multi-select exercises
- selected rows use accent border/background and a filled check
- bottom confirmation button appears only when at least one exercise is selected
- create a custom exercise from the picker
- picker can add exercises or replace a specific exercise

## Custom exercise

Fields:
- Exercise name
- Equipment
- Primary muscle group
- Secondary muscle group
- Exercise type

Equipment options:
- None
- Barbell
- Dumbbell
- Kettlebell
- Machine
- Plate
- Resistance Band
- Suspension Band
- Other

Primary/secondary muscle groups include:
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

Create is disabled visually until a name exists.

Creating a custom exercise adds it to the exercise library and immediately selects it in the picker.

## History

History cards display:
- workout title
- timestamp
- description
- time
- volume
- PR count
- optional horizontal photo strip
- first three exercises as preview
- See-more/detail action

Example prototype records include:
- Evening Push
- Leg Day
- Zone 2 + Core

History card detail action opens Workout Detail.

## Workout Detail

Shows:
- back action
- workout heading
- date/time
- title
- description
- duration
- volume
- set count
- records
- muscle split
- per-exercise set table
- calculated 1RM for weight-based sets
- Edit Workout Session control

Muscle split uses a horizontal percentage bar.

## Profile

Shows:
- avatar initials
- name / username / since date
- workout count
- hours
- PRs
- training chart
- metric switch: Volume / Hours
- range switch: 3 months / 1 year / All time
- cloud sync card

Sync behavior in prototype:
- pressing sync changes the button to a syncing state
- syncing lasts about 1.8 seconds
- then state becomes "last synced just now"

For production, this is only a prototype behavior. Do not claim real cloud synchronization exists unless a backend is implemented.

## Units

Prototype supports:
- kg
- lb

Weight display converts kg values to lb using approximately `kg × 2.205` and rounds.

Implement this behind a unit abstraction so calculations and formatting remain centralized.

## Accessibility / Android behavior

Add:
- minimum touch targets appropriate for Android
- content descriptions for icon-only controls
- semantic labels for set status controls
- accessible labels for chart controls
- keyboard-safe form handling
- state restoration for active workout where practical
- proper system back behavior
- dark theme throughout the app

Do not introduce accessibility changes that destroy the visual hierarchy; prefer semantic/accessibility improvements that leave the appearance intact.

## Development workflow

Implement in this order:

1. Design tokens/theme
2. Root scaffold + bottom navigation
3. History
4. Workout/routine list
5. Workout detail
6. Routine editor
7. Exercise picker
8. Custom exercise
9. Active workout
10. Profile
11. persistence
12. tests
13. visual regression pass

For every screen:
- first read `docs/ui-spec.md`
- inspect the corresponding prototype section
- implement the smallest reusable Compose components
- compare visual output against the prototype
- do not modify unrelated screens

## Acceptance

A screen is not complete merely because it compiles.

Before marking it done, verify:
- hierarchy matches
- colors match
- type scale matches
- spacing matches
- cards/buttons/radii match
- states match
- navigation matches
- interactions match
- loading/empty/disabled states match where present
