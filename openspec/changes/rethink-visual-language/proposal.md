# Proposal

## Why

Crayon's UI says the same thing two or three times (emoji + title + image) and
does it in a generic voice that could belong to any app. Examples: `🎨 New
Drawings`, `✨ Suggested for You`, `✅ Enter`, `Welcome!`. The result reads as
templated, has no personality, and communicates little. The current rule "prefer
emoji, icon, animation and sound" (BRANDING.md, openspec config) encourages the
pattern. Emoji are also render-dependent per device vendor, duplicated across at
least five files (category emoji maps), and overloaded (one palette emoji means
"objects", "new drawings" and "empty state").

Separately, `CrayonTheme` enables `dynamicColor` by default, so on Android 12+ the
canonical crayon palette is replaced by wallpaper colors, which also erodes the
brand's identity.

## What Changes

Guiding principle: **each thing is communicated once**, by the strongest signal
available, never by decoration stacked on a label.

- Content is its own icon: category covers use real drawings from the catalog
  instead of emoji.
- Titles become short names, not phrases. Filler copy ("Welcome!", "How would you
  like to play today?") is removed or replaced by a concrete label.
- Emoji stop being interface elements in all surfaces (child and parent).
- Parent surfaces use plain text with at most one functional icon, fixing current
  emoji use in the Parent Zone and gate.
- `dynamicColor` is turned off so the canonical palette always applies.
- Brand guidance (`docs/BRANDING.md`, `openspec/config.yaml` context) is updated to
  replace "emoji first" with the single-signal principle.

Phasing:

1. Cheap cleanup: remove emoji from titles and buttons, rewrite filler copy,
   disable `dynamicColor`.
2. Category covers from catalog drawings; consolidate the duplicated category
   mapping into one source.
Deferred (not part of this change): a custom crayon-stroke action icon set
(about 15 icons) to replace `material-icons-extended`. A 3-icon pilot (undo, brush,
delete) was drawn and did not convince the owner, so action icons stay as they are
and the idea is parked for a future change.

## Capabilities

### New Capabilities
- `visual-communication`: rules for how the UI conveys meaning to children and
  parents (single signal per concept, names over phrases, emoji not used as
  interface, parent surfaces in plain text, category identity from catalog drawings).

### Modified Capabilities
<!-- None: openspec/specs is empty. -->

## Impact

- Strings: `feature/common`, `feature/dashboard`, `feature/parents`,
  `feature/notifications` (en and es).
- Hardcoded emoji in: `CategoriesGrid`, `DrawingThumbnail`, `CategoryUtils`,
  `DrawingCell`, `ParentsScreen`, `ParentGateOverlay`, `PaintingDetailScreen`,
  `DashboardViewModel`, `ColorPalette`, `NewBadge`, `ForceUpdateDialog`.
- `Theme.kt` (`dynamicColor`), `Type.kt` (optional use of emphasized styles).
- Docs: `docs/BRANDING.md`, `docs/UI_DESIGN_SYSTEM.md`, `openspec/config.yaml`.
- Analytics: no new user-facing feature; no new events expected.

## Philosophy check

- **Non-reader audience**: the child needs no reading. Meaning moves from emoji
  and phrases to real drawings; the few remaining words are
  single names for adults and older children.
- **No ranking or comparison, no toxic gamification, no guilt copy**: unchanged;
  the copy rewrite removes pressure phrasing rather than adding any.
- **Process over result, emergent reinforcement, mental health first**: fewer
  decorative elements and stable colors favor calm. Motion stays minimal and
  spring-based; no new sounds or saturated effects.
- **Parental control and privacy**: unchanged.

## Out of Scope

- New animations, sounds, mascots or celebration effects.
- A change of typefaces (Fredoka and Nunito stay).
- Migration to `MaterialExpressiveTheme` or new Material Expressive components.
- Dark theme, onboarding, or any new feature.
- Redesign of the Lottie assets.
- A custom action icon set or any change to the current action icons.
