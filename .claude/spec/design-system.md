# Design System — Workout Tracker

## Purpose

This document is the single source of truth for reusable visual tokens and UI primitives extracted from the supplied workout-tracker prototype.

Use this document when implementing or reviewing any screen. Screen-specific layout and behavior belong in `ui-spec.md` and `screen-specs/*`, not here.

## 1. Visual character

The prototype uses a compact, premium dark fitness-dashboard aesthetic:
- nearly black app canvas
- layered dark surfaces rather than large white Material cards
- orange as the single dominant action/accent color
- restrained borders
- dense information layout
- Barlow for UI prose/headings
- IBM Plex Mono for metrics, labels, set tables, and compact metadata
- small, deliberate status colors
- minimal shadows except where depth is intentional

Do not introduce a second primary accent.

## 2. Color tokens

### Surfaces

| Token | Value |
|---|---|
| `background` | `#07080A` |
| `appSurface` | `#0B0D10` |
| `navigationSurface` | `#0E1115` |
| `inputSurface` | `#101317` |
| `cardSurface` | `#15181D` |
| `controlSurface` | `#1E2329` |
| `elevatedSurface` | `#22272F` |
| `menuSurface` | `#20252C` |
| `chartSurface` | `#101317` |

### Text

| Token | Value |
|---|---|
| `textPrimary` | `#EEF1F5` |
| `textSecondary` | `#CFD4DC` |
| `textBodyMuted` | `#AEB4BF` |
| `textTertiary` | `#8B929D` |
| `textMuted` | `#767D88` |
| `textDim` | `#6B7280` |
| `textVeryDim` | `#5C636D` |

### Accent

| Token | Value |
|---|---|
| `accent` | `#FF6A3D` |
| `accentLight` | `#FF8A63` |
| `accentDark` | `#B93A13` |
| `accentDeep` | `#C23F18` |

### Semantic status

| Token | Value | Meaning |
|---|---|---|
| `statusWarmup` | `#FFC857` | W / warm-up / PR emphasis |
| `statusFailure` | `#FF5F56` | F / failure / destructive |
| `statusDrop` | `#5AA9FF` | D / drop/de-load |
| `statusPositive` | `#7AD1A5` | positive / successful |
| `statusInfo` | `#5AA9FF` | informational |

### Borders / overlays

Use these as opacity-based tokens rather than creating arbitrary grays:
- `borderSubtle` = `rgba(255,255,255,0.06)`
- `borderDefault` = `rgba(255,255,255,0.08)`
- `borderStrong` = `rgba(255,255,255,0.12)`
- `accentSurface` = `rgba(255,106,61,0.10)`
- `accentSurfaceSelected` = `rgba(255,106,61,0.14)`
- `accentBorderSoft` = `rgba(255,106,61,0.35)`
- `accentShadow` = `rgba(255,106,61,0.50)`

## 3. Typography

### Font families

Primary:
- Barlow

Monospace:
- IBM Plex Mono

### Typography roles

| Role | Family | Size reference | Weight |
|---|---|---:|---:|
| `displayTitle` | Barlow | 27 px | 800 |
| `screenTitle` | Barlow | 25–27 px | 800 |
| `profileName` | Barlow | 21 px | 700 |
| `cardTitle` | Barlow | 18 px | 700 |
| `sectionTitle` | Barlow | 16–17 px | 700 |
| `body` | Barlow | 13–13.5 px | 400 |
| `bodyStrong` | Barlow | 13–14 px | 600 |
| `label` | IBM Plex Mono | 9–10 px | 600 |
| `metadata` | IBM Plex Mono | 10–12 px | 500 |
| `metric` | IBM Plex Mono | 15–24 px | 600–700 |
| `tab` | IBM Plex Mono | ~10 px | 600 |
| `compactValue` | IBM Plex Mono | ~14–16 px | 600 |

Android note:
- create explicit `Typography` roles/tokens
- don't substitute Material 3 default typography directly
- allow optical adjustment for native font rendering

## 4. Spacing

Prototype uses a compact spacing rhythm.

Recommended token set:

| Token | dp reference |
|---|---:|
| `space2` | 2 |
| `space4` | 4 |
| `space6` | 6 |
| `space8` | 8 |
| `space10` | 10 |
| `space12` | 12 |
| `space14` | 14 |
| `space16` | 16 |
| `space18` | 18 |
| `space20` | 20 |
| `space22` | 22 |
| `space24` | 24 |
| `space26` | 26 |
| `space28` | 28 |
| `space32` | 32 |

Default body horizontal padding:
- 16 dp

Dense metadata gaps:
- 6–10 dp

Card-to-card vertical gap:
- 12–16 dp

Major section gap:
- 20–24 dp

Do not solve every spacing problem with arbitrary values. Prefer these tokens first.

## 5. Shape system

| Token | Radius |
|---|---:|
| `phoneShell` | 46 px reference |
| `largeCard` | 18 dp |
| `card` | 16 dp |
| `metricCard` | 13–14 dp |
| `button` | 13–14 dp |
| `input` | 11–13 dp |
| `smallControl` | 7–9 dp |
| `chip` | 999 dp |
| `circle` | 50% |

## 6. Elevation and shadows

The prototype favors borders over Material elevation.

Rules:
1. Default cards should have little or no Android elevation.
2. Use a subtle shadow only when the original prototype visually floats the element.
3. Primary CTA may use a soft accent shadow.
4. Menus may use stronger separation from the background.
5. Never apply default Material elevation globally.

## 7. Buttons

### Primary button

Use for:
- Start Empty Workout
- Save
- Finish
- Confirm selection
- Create when enabled

Characteristics:
- `accent` fill
- dark/near-black foreground
- 13–14 dp radius
- compact vertical height
- semibold text
- no excessive Material padding
- optional subtle orange glow/shadow

### Secondary button

Use for:
- Edit
- Cancel
- Add Exercise
- Sync Now when not primary
- Routine secondary actions

Characteristics:
- `controlSurface` fill or transparent
- subtle border
- primary text in muted/white tones
- same shape family as primary controls

### Destructive

Use for:
- discard
- remove

Characteristics:
- do not make every destructive action bright red
- use subdued destructive styling until final confirmation
- `statusFailure` only where the prototype indicates destructive/error emphasis

## 8. Inputs

Input characteristics:
- `inputSurface`
- thin subtle border
- 11–13 dp radius
- Barlow text
- muted placeholder
- accent border/focus when active
- no default Material filled-field styling unless it is visually overridden

Numeric workout inputs should favor:
- compact width
- monospaced value text
- dense table alignment

## 9. Chips

Chip states:
- default: transparent/control surface + subtle border
- selected: translucent accent background + accent border
- selected text: `accentLight`

Chips are used for:
- equipment
- muscles
- exercise types
- compact filters / ranges

Do not use large Material AssistChip dimensions.

## 10. Cards

### Standard card

- `cardSurface`
- 16–18 dp radius
- 1 px subtle border
- compact internal padding

### Inner card

- `inputSurface` or `controlSurface`
- smaller radius
- used for set tables, exercise previews, charts, and nested sections

### Metric card

- `cardSurface`
- 13–14 dp radius
- compact padding
- IBM Plex Mono for values

## 11. Navigation

Bottom navigation:
- `navigationSurface`
- top subtle divider
- 3 items
- active icon/label = accent
- inactive = very dim text
- compact label
- generous bottom inset for gesture navigation

Top bars:
- dark/translucent
- sticky
- subtle bottom divider
- no large Material TopAppBar height unless overridden

## 12. Set-state indicators

Set state cycle:
- normal numeric state
- W = `statusWarmup`
- F = `statusFailure`
- D = `statusDrop`

The state must be visually recognizable without color alone:
- letter content changes
- border/background changes
- accessibility label describes the state

Completed:
- accent-filled check
- dark foreground icon
- fields may receive accent-tinted background

## 13. Charts

Chart characteristics:
- dark chart container
- minimal gridlines
- accent data bars
- small mono labels
- compact axis presentation
- range and metric controls above/below chart

The chart must communicate data without overwhelming the screen.

## 14. Icons

The prototype uses small geometric/line icons rather than visually heavy iconography.

Android:
- use vector drawables / Compose icons
- keep stroke/visual weight consistent
- prefer 18–20 dp for header/action icons
- use 14–18 dp for dense set-table icons
- provide content descriptions for icon-only controls

Do not substitute colorful icon packs.

## 15. Images

Prototype photo areas are placeholders/visual fixtures.

Production:
- preserve aspect ratio and card dimensions
- use rounded clipping
- avoid introducing brightly colored image treatment unless actual product data requires it

## 16. Theme

Only dark theme is specified by the prototype.

Android implementation:
- configure dark Material theme as a base
- override all relevant colors with these tokens
- do not expose automatic light mode unless product requirements later add it

## 17. Component rules

Reusable components should own:
- visual tokens
- padding
- radius
- typography role
- standard interaction state

Screen composables should own:
- arrangement
- screen-specific state
- navigation callbacks

Avoid:
- screen-specific duplicated button styling
- literal color strings inside screens
- one-off radii
- repeated typography definitions

## 18. Design-system acceptance

A visual change is correct when:
- it matches the prototype
- it uses an existing design token
- it doesn't require creating an unexplained new visual pattern

If a new token is genuinely necessary:
1. add it here
2. explain why
3. use it consistently
4. do not silently create it inside a screen
