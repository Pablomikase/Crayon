# Proposal

## Why

A Google Play review reports that the thinnest brush is still too thick to paint
inside narrow areas of a template. Today the brush thickness is a raw pixel value
(10px..75px) mapped linearly onto the slider, so the minimum is coarse, the thin
range occupies only ~15% of the slider travel, and the stroke looks relatively
thicker on lower-resolution phones (10px is ~1.6% of the canvas width on a 720px
phone vs ~0.9% on a tablet). Fast strokes also drop intermediate touch samples,
which makes thin lines look jagged.

## What Changes

- Express brush thickness as a fraction of the canvas width instead of raw
  pixels, so a given slider position covers the same proportion of the drawing
  on every device.
- Lower the minimum thickness to roughly half of today's thinnest stroke
  (0.6% of the canvas width) while keeping the maximum equivalent to today's
  (8% of the canvas width).
- Map the existing `ThicknessPreviewPill` slider to thickness through an
  exponential curve, so the thin range takes about half of the slider travel.
- Keep the initial default visually equivalent to today's 20px default.
- Capture every touch sample of a stroke (including batched historical samples)
  and smooth the path, so thin strokes follow the finger faithfully.
- Keep every thickness indicator consistent with the new unit: the slider's wavy
  preview, the magnifier brush circle, the eraser, and the saved PNG.
- Report the slider position (0..1) instead of raw pixels in the
  `brush_thickness_changed` analytics event. **BREAKING** for analytics
  dashboards that read the old pixel value.

## Capabilities

### New Capabilities
- `canvas-brush`: brush and eraser stroke behavior on the drawing canvas:
  thickness range, unit and slider mapping, and stroke fidelity to the finger.

### Modified Capabilities
<!-- None: no existing spec covers the drawing canvas. -->

## Philosophy check

1. Non-reader audience: thickness stays a purely visual control (a wavy line that
   grows thinner or thicker); no text or numbers are added.
2. No ranking or comparison: not affected.
3. No toxic gamification: not affected.
4. Process over result: a finer brush lets the child do what they intend; it does
   not judge accuracy or reward "staying inside the lines".
5. Emergent reinforcement: not affected.
6. Mental health first: removes a source of frustration (paint spilling over thin
   areas) and keeps the existing calm spring animation on the slider.
7. Parental control: not affected.

The child needs no reading to use the change.

## Out of scope

- Pinch-to-zoom and panning on the canvas (considered; deferred until there is
  evidence that precision, not thickness, is the blocker).
- Fixed-size thickness presets replacing the slider.
- Pressure sensitivity or stylus-specific brushes.
- New brush types or textures.
- Changes to saved paintings: they are stored as PNG, so no migration is needed.

## Impact

- `feature/paintingcanvas`: `ThicknessPreviewPill`, `BrushConfiguration`,
  `EditorViewModel` (touch handling, default thickness, export), `DrawingArea`,
  `MagnifierView`.
- `feature/common`: `AnalyticsManager.logBrushThicknessChanged` parameter.
- Firebase Analytics: `brush_thickness_changed` payload changes meaning.
- No domain, data or app module changes; no new dependencies.
