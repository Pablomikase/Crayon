# home-screen Specification

## Purpose

Defines how the child-facing Home screen presents its sections visually, so that content appears complete, calm and readable without text.

## Requirements

### Requirement: Sections enter without overlapping or clipping
The Home screen SHALL reveal its sections top to bottom with a short falling and fading motion. During the motion, no section MUST cover another and no part of a section MUST be cut off.

#### Scenario: Opening Home
- **WHEN** Home finishes loading for the first time
- **THEN** the sections appear one after another from top to bottom
- **AND** every visible element is drawn whole, without overlapping a neighboring section

### Requirement: Entry animation keeps the layout stable
The Home screen SHALL reserve the space of every section before it becomes visible, so that no section changes its resting position while others appear.

#### Scenario: A later section appears
- **WHEN** a section starts its entrance
- **THEN** the sections already shown stay in place

### Requirement: Hidden sections ignore touches
A section that has not started to appear MUST NOT react to touches.

#### Scenario: Early tap
- **WHEN** the child taps where a still-invisible section will appear
- **THEN** nothing happens

### Requirement: Entry animation does not replay on configuration change
The Home screen SHALL show its sections already in place after a configuration change.

#### Scenario: Rotating the device
- **WHEN** the device is rotated after the sections have appeared
- **THEN** all sections are shown immediately without animating

### Requirement: Category cards show complete shadows
Every category card SHALL display its full shadow, whatever its row and the number of columns.

#### Scenario: Two or more rows
- **WHEN** the categories fill more than one row
- **THEN** the shadows of the bottom row look the same as those of the rows above

#### Scenario: Incomplete last row
- **WHEN** the last row has fewer cards than columns
- **THEN** its cards keep the same width as the others, with complete shadows

### Requirement: Category icons are shown whole
Every category emoji icon SHALL be fully visible, whatever the system font size.

#### Scenario: Large system font
- **WHEN** the device uses the largest font size
- **THEN** no category emoji is cut off
