# Proposal

## Why

When Home opens, its sections fall from half their own height, one over another, so elements look sliced by an invisible limit. In the Categories section, the shadow of the bottom row of cards is cut off. Both make the first screen a child sees look broken.

## What Changes

- Home sections enter with a short fall (about 24dp) plus a fade, without covering each other and without moving the layout.
- Each section's space is reserved from the first frame.
- Category cards show their full shadow in every row.
- Category emoji icons are shown whole.
- No breaking changes.

## Capabilities

### New Capabilities
- `home-screen`: visual behavior of the Home screen, covering how its sections appear and how they are rendered.

### Modified Capabilities

None.

## Impact

- `feature/home`: `HomeScreen.kt`, `CategoriesGrid.kt`, new tests and test dependencies.
- `feature/common`: `CrayonAnimations.sectionEnter()` is only used by Home and becomes unused.
- No data, domain, navigation or API changes.

## Philosophy check

- Non-reader audience: the change is purely visual and needs no reading.
- No ranking, comparison, gamification, trophies or notifications are added.
- Process over result: not affected.
- Mental health first: a shorter, cleaner entrance is calmer.
- Parental control and privacy: not affected.

## Out of scope

- Other screens and tab transitions.
- Whether the entry animation replays when returning to the Home tab.
- Redesign of cards, carousels or section order.
