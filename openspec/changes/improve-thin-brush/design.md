# Design

## Context

See proposal.md (Why) for the motivation and specs/canvas-brush/spec.md for the
required behavior. The current state that shapes the approach:

- `BrushConfiguration.thickness` is a raw pixel width (default 20f), used directly as
  `Stroke(width = ...)` in `DrawingArea` and `MagnifierView`, and multiplied by
  `scaleX` (output width / UI canvas width) when exporting to the 1200x1500 PNG in
  `EditorViewModel.renderCanvasToBitmap`.
- `ThicknessPreviewPill` maps the drag position linearly onto 10f..75f and draws a
  wavy preview line between 3f and 18f.
- `EditorViewModel` handles `MotionEvent.ACTION_MOVE` with a single
  `path.lineTo(event.x, event.y)`; batched historical samples are ignored.
- Paintings are saved as PNG files, so no stored stroke data depends on the unit.
- The eraser reuses the brush thickness with the canvas background color.

## Goals / Non-Goals

**Goals:**
- One source of truth for the thickness curve, unit-testable without Android.
- No new state in the ViewModel about canvas size; renderers already know their size.
- Keep the slider component, its spring pulse and wave animation as they are.

**Non-Goals:**
- Rescaling already-drawn strokes when the canvas size changes (rotation or
  window resize). Paths stay in UI pixel coordinates as today.
- Changing how undo/redo, mirror mode or the aspect-ratio use case work.

## Decisions

### 1. Store thickness as a canvas-width fraction in `BrushConfiguration`

`BrushConfiguration.thickness` becomes a fraction of the canvas width (0.006..0.08).
Each renderer converts at draw time:

```
 DrawingArea      width = thickness * size.width          (DrawScope size)
 MagnifierView    width = thickness * canvasBounds.width  (then zoom transform)
 Export           width = thickness * outputWidth         (replaces thickness * scaleX)
```

Rationale: every renderer already knows its own width, so the ViewModel never needs
the live canvas size, and the export formula gets simpler. The value is captured
per stroke in `BrushConfiguration`, so changing the slider never affects existing
strokes.

Alternatives considered:
- Keep pixels and scale by density (dp): fixes density differences but not canvas
  size differences (phone 85% width vs tablet 90% height), which are what make the
  stroke too thick relative to template areas.
- Keep pixels and store the canvas width in state: adds state that must be kept in
  sync with layout and rotation for no benefit.

The field keeps its name but gets a KDoc stating the unit; renaming it to
`thicknessFraction` is acceptable if it reads more clearly during implementation.

### 2. A pure `BrushThickness` mapping object in `feature/paintingcanvas`

```
 MIN = 0.006   MAX = 0.08   RATIO = MAX / MIN ~ 13.3

 fromSliderPosition(p) = MIN * RATIO ^ p.coerceIn(0, 1)
 toSliderPosition(f)   = ln(f.coerceIn(MIN, MAX) / MIN) / ln(RATIO)
 DEFAULT               = 0.022            (p ~ 0.50)

 p:     0.0    0.25    0.5    0.75    1.0
 f:   0.006  0.0115  0.022  0.042   0.08
```

`ThicknessPreviewPill` works in slider position internally: drag/tap produce `p`,
it emits `fromSliderPosition(p)` through `onThicknessChange`, and it places its
thumb with `toSliderPosition(thickness)`. The wavy preview interpolates its visual
width from `p`, with the visual minimum lowered (e.g. 3f -> 1.5f) so the thin end
is clearly thinner.

Rationale: an exponential curve gives equal perceived steps in thickness, matching
how people judge line width, and the inverse lets the thumb round-trip exactly.
Kept in the feature module because it is a UI mapping; it has no Android imports,
so it is testable with plain JUnit.

Default: 20px on a 1080px phone canvas (~918px wide) is ~0.022, so the first stroke
looks the same as before on the most common devices.

Alternatives considered: quadratic curve (`MIN + (MAX - MIN) * p^2`) - simpler, but
the thin end still compresses and the middle of the slider lands around 2.3%,
thicker than desired. Fixed presets - rejected by the user in exploration.

### 3. Consume historical samples and smooth with midpoint quadratics

On `ACTION_MOVE`, iterate `0 until event.historySize` with `getHistoricalX/Y(i)`,
then the current `x/y`, and append each point to the path. Smoothing uses the
midpoint technique: keep the last point; for each new point `c`, call
`quadraticTo(last.x, last.y, (last.x + c.x) / 2, (last.y + c.y) / 2)`. On
`ACTION_UP`, `lineTo` the final point so the stroke ends under the finger.

`pathVersion` is still incremented once per `MotionEvent`, not per sample, so the
number of recompositions does not grow.

Point appending lives in a small pure helper (e.g. `StrokeSmoother` taking points
and a path sink) so the midpoint logic can be unit-tested with a fake sink;
`MotionEvent` extraction stays in the ViewModel.

Rationale: midpoint quadratics are the standard low-cost smoothing for touch
input, need no look-ahead (no lag), and the resulting `Path` is reused unchanged by
the canvas, the magnifier, mirror mode and the export.

Alternatives considered: Catmull-Rom splines (smoother but need one point of
look-ahead, which lags the live stroke); time/distance filtering (drops detail,
the opposite of the goal).

### 4. Analytics

| Event | Params | When |
|-------|--------|------|
| `brush_thickness_changed` (existing) | `position` (Double, 0..1), `timestamp` | Once, when the child releases the slider or taps it |

The event name stays so existing funnels keep working; the parameter becomes
`position` (slider position) instead of `thickness` (pixels), so old and new values
are never mixed in the same parameter. `AnalyticsManager.logBrushThicknessChanged`
takes the position; `EditorViewModel` converts with `toSliderPosition` before
logging. No personal data is sent.

### 5. Module boundaries

All changes stay in `feature/paintingcanvas` plus one signature in
`feature/common` (`AnalyticsManager`). No domain, data or app changes; no new
dependencies.

## Risks / Trade-offs

- [The thinnest stroke (~3.7px on a 720px phone) may look faint or aliased] ->
  Anti-aliasing stays on; check on a low-resolution device during QA.
  `MIN` was raised from 0.004 to 0.006 after the first device review found 0.4%
  too thin to read comfortably.
- [A thin eraser can leave hard-to-see specks] -> Accepted; the eraser can still be
  made thick, and undo remains available.
- [Smoothing changes how existing users feel the stroke] -> The midpoint curve passes
  very close to every sample; validate the feel with a few drawings before release.
- [Analytics dashboards that read `thickness` stop getting values] -> Note it in the
  release notes for the analytics owner; old data stays readable under `thickness`.
- [More path segments per stroke from historical samples] -> Typically 1-4 extra
  points per frame; negligible for `Path` rendering, and recomposition count is
  unchanged.

## Migration Plan

No data migration: paintings are PNG files and brush settings are not persisted
between sessions. Rollback is a plain revert of the release.
