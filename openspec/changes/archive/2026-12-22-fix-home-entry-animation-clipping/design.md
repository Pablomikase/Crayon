# Design

## Context

See proposal.md for motivation. Current state:

- `HomeScreen` wraps each `LazyColumn` item in `AnimatedVisibility` with `sectionEnter()`: a slide from minus half the section height plus a fade. Hidden items take no space, and a later item is drawn over an earlier one.
- A fade with alpha below 1 may render into an offscreen buffer limited to the section bounds, clipping shadows and scaled content.
- Compose 1.10.0 does not add its own clip to `AnimatedVisibility` for slide plus fade, so that is not the cause.
- `CategoriesGrid` is a `LazyVerticalGrid` with an exactly computed height and no vertical content padding. A scroll container clips at its main-axis bounds, which cuts the bottom row shadow.

## Goals / Non-Goals

**Goals:** complete rendering during and after the entrance, stable layout, spring motion.

**Non-Goals:** changing section content, order, timing between sections, or press animations.

## Decisions

1. **Always compose sections; animate only the layer.** A modifier in `feature/home` animates `translationY` (from -24dp to 0) and `alpha` in `graphicsLayer`.
   - 24dp is smaller than the 32dp gap between sections, so sections cannot overlap.
   - Alternative: keep `AnimatedVisibility` with a smaller offset. Rejected because layout jumps and fade clipping would remain.
2. **Offscreen fade with enlarged layer bounds.** The layer is 24dp larger than the section on every side, so the buffer also holds shadows. A matching padding keeps the content and the layout unchanged.
   - Alternative: `CompositingStrategy.ModulateAlpha`, which needs no buffer. Rejected after testing on a device: card shadows showed through the cards while fading.
3. **Springs for both offset and alpha**, following the project motion convention (the current fade uses a tween).
4. **Block input while a section is hidden**, since it now exists in the layout.
5. **Categories as `Column` of `Row`s** instead of `LazyVerticalGrid`. All cards are already shown at once, so laziness gives nothing, and the height calculation goes away. Incomplete rows are filled with weighted spacers.
   - Alternative: add bottom content padding to the grid and to its height. Smaller, but keeps the fragile calculation.
6. **Remove `sectionEnter()`** from `feature/common`; Home is its only user.
7. **Size the category emoji in dp** (56dp inside the 72dp icon box), so neither its glyph width nor the system font scale cuts it off.

Module rules are respected: changes stay in `feature/home` and `feature/common`.

## Analytics

No new Firebase Analytics events: this is a visual fix. Existing Home events must keep firing.

## Risks / Trade-offs

- Each fading section uses a buffer larger than itself -> only for the fraction of a second the fade lasts.
- Invisible sections are exposed to accessibility services for under half a second -> accepted unless testing shows a problem.
- Shadows cannot be asserted reliably in tests -> verify visually.
