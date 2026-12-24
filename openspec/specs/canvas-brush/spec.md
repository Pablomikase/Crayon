# canvas-brush Specification

## Purpose

Defines how the brush and eraser behave on the drawing canvas: the range and unit
of stroke thickness, how the child selects it, and how faithfully a stroke follows
the finger, so children can paint both broad areas and narrow template regions.

## Requirements

### Requirement: Thickness is relative to the canvas width
Brush and eraser thickness SHALL be defined as a fraction of the drawing canvas
width, so the same thickness setting covers the same proportion of the drawing on
any device, screen density or window size.

#### Scenario: Same setting on different screens
- **GIVEN** the same slider position on a 720px-wide phone and on a tablet
- **WHEN** the child draws a stroke on each device
- **THEN** both strokes are the same width relative to their canvas width

#### Scenario: Saved painting keeps proportions
- **WHEN** the child saves a drawing made with a given thickness
- **THEN** the stroke in the saved image has the same width relative to the image width as on screen

### Requirement: Thickness range
The selectable thickness SHALL range from 0.6% to 8% of the canvas width.

#### Scenario: Thinnest setting
- **WHEN** the child moves the thickness slider fully to the thin end
- **THEN** the stroke width is 0.6% of the canvas width

#### Scenario: Thickest setting
- **WHEN** the child moves the thickness slider fully to the thick end
- **THEN** the stroke width is 8% of the canvas width

### Requirement: Slider maps thickness on an exponential curve
The thickness slider SHALL map its position to thickness exponentially, so the
thin part of the range (up to about 2.2% of the canvas width) occupies about the
first half of the slider travel and thickness changes smoothly and monotonically.

#### Scenario: Middle of the slider is still thin
- **WHEN** the slider is at the middle of its travel
- **THEN** the thickness is about 2.2% of the canvas width

#### Scenario: Thickness always grows towards the thick end
- **WHEN** the child drags the slider from the thin end to the thick end
- **THEN** the stroke thickness increases continuously without jumps or reversals

### Requirement: Default thickness
When a canvas opens, the brush thickness SHALL default to about 2.2% of the
canvas width, matching how thick the previous default looked on a typical phone.

#### Scenario: Opening a canvas
- **WHEN** the child opens a template or a blank canvas
- **THEN** the brush thickness is about 2.2% of the canvas width and the slider sits at its middle

### Requirement: Thickness is shown visually, without text
The child-facing thickness control SHALL communicate thickness only visually: its
preview line SHALL become clearly thinner at the thin end and thicker at the thick
end, with no numbers, labels or emoji.

#### Scenario: Preview at the thin end
- **WHEN** the slider is at the thin end
- **THEN** the preview line is visibly thinner than at any other position

#### Scenario: No text in the control
- **WHEN** the thickness control is displayed
- **THEN** it shows no numeric value, word or emoji

### Requirement: Thickness indicators stay consistent
Every place that shows or uses the current thickness SHALL use the same canvas-
relative thickness: the stroke on the canvas, the magnifier brush indicator, the
eraser and the saved image.

#### Scenario: Magnifier indicator matches the stroke
- **WHEN** the child draws with the magnifier visible
- **THEN** the magnifier brush indicator matches the width of the stroke being drawn, at the magnifier's zoom

#### Scenario: Eraser uses the selected thickness
- **WHEN** the child selects the eraser at the thin end of the slider
- **THEN** the eraser removes paint with a width of 0.6% of the canvas width

### Requirement: Strokes follow every touch sample
A stroke SHALL include every touch position the device reports, including
positions batched between screen frames, so fast movements do not skip parts of
the path.

#### Scenario: Fast stroke
- **WHEN** the child draws a quick curve faster than the screen refresh rate
- **THEN** the stroke passes through every reported touch position, not only one per frame

### Requirement: Strokes are smooth
Strokes SHALL be rendered as smooth curves between touch positions rather than
straight segments, so thin curved lines do not look jagged.

#### Scenario: Drawing a circle with a thin brush
- **WHEN** the child draws a circle with the thinnest brush
- **THEN** the stroke appears as a continuous curve without visible corners between samples

#### Scenario: Saved image matches the screen
- **WHEN** the child saves a drawing with smooth strokes
- **THEN** the saved image shows the same smooth curves as the canvas

### Requirement: Thickness change is measured anonymously
When the child finishes adjusting the thickness, the app SHALL log a
`brush_thickness_changed` event carrying the slider position from 0 to 1, not
pixels, and no personal data.

#### Scenario: Releasing the slider
- **WHEN** the child releases the slider at the thin end
- **THEN** a `brush_thickness_changed` event is logged with a slider position of 0

#### Scenario: Dragging logs only once
- **WHEN** the child drags the slider continuously and then releases it
- **THEN** exactly one `brush_thickness_changed` event is logged, with the final position
