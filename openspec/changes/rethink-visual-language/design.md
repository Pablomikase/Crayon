# Design

## Context

See `proposal.md` for motivation. Relevant current state:

- Category identity is a hardcoded emoji, duplicated in `CategoriesGrid`,
  `DrawingThumbnail`, `CategoryUtils`, `ParentsScreen` and `DashboardViewModel`.
- Action icons come from `material-icons-extended` and are not changed here.
- `CrayonTheme` uses `dynamicColor = true` by default.

## Goals / Non-Goals

**Goals:**
- One source of truth for category identity, based on catalog drawings.
- Titles and buttons free of decorative emoji and filler phrases.
- The canonical palette always applies.

**Non-Goals:**
- Any change to action icons (parked, see proposal).
- Animated or per-category accent effects.

## Decisions

### D1. Accessibility labels stay as they are
Icon-only controls keep their existing `*_description` strings as `contentDescription`.
Removing visible emoji and phrases does not remove screen-reader labels.

### D2. Category identity comes from catalog drawings
Category cover = a designated drawing per category, resolved in one place in
`feature/common` (replacing the five emoji maps). The mapping is data, not UI code.
Alternative: keep emoji in one shared map (rejected: still render-dependent and generic).

### D3. Dynamic color off
`CrayonTheme` default becomes `dynamicColor = false`, so the canonical palette always applies.
The parameter stays, to avoid touching call sites.

### Analytics
No new user-facing feature, so no new events. Existing events are untouched.

### Module rules
The category mapping lives in `feature/common`. Domain stays pure Kotlin;
no feature depends on `app` or `data`.

## Risks / Trade-offs

- [Some drawings in the catalog make poor category covers] → Choose covers by hand per
  category and allow a fallback cover.
- [Disabling dynamic color changes appearance on Android 12+ devices] → Intended;
  verify contrast of the canonical palette on each screen.
- [Shorter titles leave screens feeling bare] → Review each screen after phase 1 before
  moving to phase 2.

## Migration Plan

Phase by phase as in `proposal.md`. Each phase is shippable on its own.
Rollback is reverting the phase commit.

## Open Questions

- Which drawing is the cover for each category (decided during phase 2).

## Parked: custom action icons

Style notes from the pilot, kept for a future change: 24 grid, stroke 2.4, round caps,
small baked-in wobble, single tint color, Android vector drawable with strokes (supported
natively). The pilot (undo, brush, delete) looked too clean to read as crayon, and the
delete icon was cramped at 24 dp.
