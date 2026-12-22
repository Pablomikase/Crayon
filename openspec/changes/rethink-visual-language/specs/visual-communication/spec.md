# Spec Delta

## Purpose

Defines how Crayon conveys meaning to children and to parents: each concept is
communicated once, with the strongest signal, without decorative emoji or filler
phrases, and with the canonical brand palette always applied.

## ADDED Requirements

### Requirement: Single signal per concept
The UI SHALL communicate each concept with one primary signal (a drawing, a short name,
or an action icon) and MUST NOT stack an emoji or decorative symbol on a label that
already names the concept.

#### Scenario: Section title on the home screen
- **WHEN** a home section such as new drawings, recent paintings or categories is shown
- **THEN** its title is a short name with no emoji or decorative symbol

#### Scenario: Button with a text label
- **WHEN** a button has a visible text label such as "Enter" or "Update"
- **THEN** the label is not prefixed or suffixed with an emoji

### Requirement: Names instead of phrases
Child-facing titles SHALL be short names. Greeting and prompt phrases that do not
identify a destination or action MUST NOT be shown.

#### Scenario: Play mode selection
- **WHEN** the play modes are shown on the home screen
- **THEN** no prompt phrase such as "How would you like to play today?" is displayed above them

#### Scenario: Gallery title
- **WHEN** the gallery or drawing picker is shown
- **THEN** its title is a short name for that area

### Requirement: Emoji are not interface elements
The app SHALL NOT use emoji as interface elements (titles, buttons, category identity,
status or empty-state markers, notification titles) on child-facing or parent-facing
surfaces.

#### Scenario: Notification title
- **WHEN** a notification is posted to the device
- **THEN** its title and body contain plain text with no emoji

#### Scenario: Empty or error state
- **WHEN** an empty or error state is shown to the child
- **THEN** it is conveyed with a graphic (drawing, illustration or icon) and not with an emoji glyph

### Requirement: Category identity from catalog drawings
Each drawing category SHALL be represented by a cover taken from the catalog: a bundled
drawing when the category has one, otherwise its manifest icon. The same cover MUST be used
for that category on every screen. A category with no cover SHALL show its name alone.

#### Scenario: Category on home and drawing picker
- **WHEN** the same category appears on the home screen and in the drawing picker
- **THEN** both show the same drawing cover for it

#### Scenario: Category without a cover
- **WHEN** a category has neither a bundled cover nor a manifest icon
- **THEN** only its name is shown and no emoji is rendered

#### Scenario: Cover is not read
- **WHEN** a child who cannot read views the categories
- **THEN** each category is recognizable from its cover without reading its name

### Requirement: Parent surfaces use plain text
Parent-facing surfaces (Parent Zone, activity summary, parent gate, notifications,
settings) SHALL use normal readable text, warm and free of guilt or pressure, with at most
one functional icon per element and no emoji.

#### Scenario: Activity summary
- **WHEN** a parent opens the activity summary
- **THEN** statistics and category breakdown are shown as text and numbers without emoji

#### Scenario: Parent gate
- **WHEN** the parent gate is displayed
- **THEN** its instruction and submit button are plain text with no emoji

#### Scenario: Notification copy
- **WHEN** any notification text is defined
- **THEN** it contains no ranking, streak, comparison or guilt-based wording

### Requirement: Canonical palette always applies
The app SHALL render its brand colors from the canonical crayon palette on every device
and MUST NOT replace them with colors derived from the user's wallpaper.

#### Scenario: Android 12 or newer
- **WHEN** the app runs on a device that supports wallpaper-based dynamic color
- **THEN** the screens still use the canonical crayon palette

### Requirement: Accessibility labels are preserved
Every icon-only control SHALL keep a text description for assistive technologies after
visible emoji and phrases are removed.

#### Scenario: Screen reader on an action button
- **WHEN** a screen reader focuses an icon-only action button
- **THEN** it announces the action's existing description
