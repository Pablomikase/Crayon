# Tasks

## 1. Setup

- [x] 1.1 Create branch `feature/improve-thin-brush` from `devel` and verify `git branch --show-current` prints it

## 2. Thickness curve (pure mapping)

- [x] 2.1 Write failing JUnit tests for `BrushThickness` in `feature/paintingcanvas/src/test`: `fromSliderPosition(0) == 0.006`, `fromSliderPosition(1) == 0.08`, `fromSliderPosition(0.5) ~ 0.022`, monotonic increase over 0..1, clamping outside 0..1, `toSliderPosition(fromSliderPosition(p)) ~ p` round-trip, and `toSliderPosition(DEFAULT) ~ 0.50`; verify they fail with `./gradlew :feature:paintingcanvas:testDebugUnitTest`
- [x] 2.2 Implement `BrushThickness` (MIN, MAX, DEFAULT, `fromSliderPosition`, `toSliderPosition`) with no Android imports and verify the tests from 2.1 pass

## 3. Canvas-relative thickness in state and rendering

- [x] 3.1 Update `EditorViewModelTest`: initial `brushConfiguration.thickness == BrushThickness.DEFAULT`, `UpdateToolThickness` stores the fraction as given, and the eraser stroke inherits the fraction; verify the new assertions fail first, then pass
- [x] 3.2 Change `BrushConfiguration.thickness` to a canvas-width fraction (KDoc states the unit, default `BrushThickness.DEFAULT`) and the ViewModel default; verify 3.1 passes
- [x] 3.3 Render width as `thickness * size.width` in `DrawingArea` (normal and mirrored strokes); verify on a device that the thinnest stroke is visibly thinner than before and mirror mode draws both halves with the same width
- [x] 3.4 Render width as `thickness * canvasBounds.width` in `MagnifierView` for strokes and the brush indicator circle; verify on a device that the indicator matches the live stroke width at 2x
- [x] 3.5 Export width as `thickness * outputWidth` in `renderCanvasToBitmap` (normal and mirrored paths) and add a unit/Robolectric test, or an instrumented test if bitmap rendering needs a device, asserting the exported stroke width ratio equals the on-screen ratio; verify the test passes

## 4. Slider with exponential curve

- [x] 4.1 Update `ThicknessPreviewPill` to work in slider position: tap/drag compute `p`, emit `BrushThickness.fromSliderPosition(p)`, place the thumb with `toSliderPosition(thickness)`, and interpolate the wavy preview width from `p` with a lower visual minimum; verify with a Compose UI test that a tap at the far left emits 0.006 and at the far right emits 0.08
- [x] 4.2 Remove the old pixel constants (`MIN_THICKNESS`, `MAX_THICKNESS`) and update KDoc; verify `./gradlew detekt` reports no unused constants and the pill preview still runs its spring pulse
- [x] 4.3 Check `ColorThiknessSlider` and any other caller of `UpdateToolThickness` for pixel assumptions and convert them to fractions; verify with `grep -rn "UpdateToolThickness" feature/` that every caller passes a fraction

## 5. Stroke fidelity

- [x] 5.1 Write failing JUnit tests for a pure `StrokeSmoother` with a fake path sink: first point issues `moveTo`, each next point issues `quadraticTo(last, midpoint)`, `finish()` issues `lineTo(last)`, and a batch of N points produces N segments; verify they fail
- [x] 5.2 Implement `StrokeSmoother` and verify 5.1 passes
- [x] 5.3 Use `StrokeSmoother` in `EditorViewModel` for `ACTION_DOWN`/`ACTION_MOVE`/`ACTION_UP`, feeding every `getHistoricalX/Y(i)` sample before the current one and incrementing `pathVersion` once per event; add a ViewModel test with a `MotionEvent` carrying historical samples (Robolectric or `MotionEvent.obtain` + `addBatch`) asserting all samples reach the path; verify the test passes
- [x] 5.4 Verify on a device that a fast circle drawn with the thinnest brush has no visible corners, and that undo, mirror mode and save still behave as before

## 6. Analytics

- [x] 6.1 Change `AnalyticsManager.logBrushThicknessChanged` to take the slider position and send it as `position` (Double 0..1) on `brush_thickness_changed`; update its unit test, if any, and verify it passes
- [x] 6.2 Convert with `BrushThickness.toSliderPosition` in the `LogThicknessChange` handler and add a ViewModel test asserting the logged value is 0 for the thinnest setting and that a drag logs exactly once; verify the test passes
- [x] 6.3 Update the analytics catalog in `docs/DEVELOPMENT_GUIDE.md` (event `brush_thickness_changed`, param `position` 0..1, replaces `thickness`) and verify the doc entry matches the code

## 7. Docs and integration checks

- [x] 7.1 Update `feature/paintingcanvas/README.md` to describe thickness as a canvas-width fraction with an exponential slider and smoothed strokes; verify the README no longer mentions the 10..75 px range
- [x] 7.2 Run `./gradlew spotlessApply detekt test` and verify all pass
- [x] 7.3 Manual QA on a low-resolution phone (~720px wide) and a tablet: the thinnest stroke fits inside narrow template areas, looks proportionally the same on both, the default stroke looks like before, and the saved PNG matches the screen

## Workflow follow-up

- Open a PR from `feature/improve-thin-brush` to `devel`.
- Archive the change after the PR is merged.
