# Tasks

## 1. Guard test for emoji-free strings

- [x] 1.1 Write a failing unit test in `feature/common` that scans every `strings.xml` (en and es) across feature modules and fails if any string contains an emoji. Verify it fails today and lists the offending keys (`./gradlew :feature:common:test`).

## 2. Phase 1: copy and emoji cleanup

- [x] 2.1 Rewrite the child-facing strings (home section titles, play mode hero title, welcome title and subtitle, "soon" label, force update title, body and button) as short names with no emoji, in en and es. Verify the guard test (1.1) passes for `feature/common`.
- [x] 2.2 Rewrite the parent-facing strings and notification strings (`feature/notifications`, `feature/parents`) as plain text with no emoji and no guilt wording, in en and es. Verify the guard test passes for those modules.
- [x] 2.3 Remove hardcoded emoji from UI code: parent gate, parents screen, painting detail, new badge, force update dialog, empty and error states in dashboard and home. Replace with a drawing or illustration where the state needs a visual, or with nothing. Verify with a grep for emoji ranges over `src/main` Kotlin files returning no UI matches except the category maps, which are removed in 3.3.
- [x] 2.4 Remove the `emoji` field from the download error models in the domain and from the code that builds them, and replace hardcoded error text in view models (`EditorViewModel`, `PaintingDetailViewModel`) with string resources. Verify existing tests are updated and `./gradlew test` passes.
- [ ] 2.5 Set `CrayonTheme` default to `dynamicColor = false`. Verify with a unit or UI test that the color scheme equals the canonical palette on an API 31+ configuration, and check contrast on home, canvas and parents screens by running the app on a device.
- [ ] 2.6 Confirm accessibility: every icon-only control still has its `*_description` string. Verify with a Compose UI test that reads content descriptions on the canvas toolbar and painting detail actions.
- [x] 2.7 Update `docs/BRANDING.md` (voice section and anti-patterns) and `docs/UI_DESIGN_SYSTEM.md` to replace "emoji first" with the single-signal principle, and update the `context` of `openspec/config.yaml` the same way. Verify no remaining document says to prefer emoji for child-facing UI (`grep -in emoji`).
- [x] 2.8 Review each changed screen on a device after this phase and note anything that feels bare. Verify with screenshots of home, drawings, paintings, parents and force update.

## 3. Phase 2: category covers from catalog drawings

- [x] 3.1 Agree with the owner which catalog drawing is the cover for each category and the fallback cover. Decided: only animals ships bundled drawings (lion), the other categories use the remote manifest icon, and with neither the category name alone is shown. Verify the decision is recorded in design.md.
- [x] 3.2 Write failing unit tests for a single category cover resolver in `feature/common`: known category returns its cover, unknown category returns the fallback, same input gives the same output. Verify they fail first.
- [x] 3.3 Implement the resolver and delete the five emoji maps (`CategoriesGrid`, `DrawingThumbnail`, `CategoryUtils`, `ParentsScreen`, `DashboardViewModel`). Verify the unit tests pass and a grep finds no remaining category emoji map.
- [ ] 3.4 Use the covers in the home categories grid, drawing picker headers and paintings headers. Verify with a UI test that the same category shows the same cover on home and in the picker, and with screenshots on a device.
- [x] 3.5 Show category names as text in the parents summary instead of emoji. Verify with a unit test on the parents state and a screenshot of the summary.
- [x] 3.6 Update `feature/common/README.md` and `docs/UI_DESIGN_SYSTEM.md` with the cover resolver. Verify the documented usage matches the code.

## 4. Analytics and final checks

- [x] 4.1 Confirm no new user-facing feature is added and no new analytics events are needed; existing events are unchanged. Verify by diffing analytics calls before and after (`grep logEvent`).
- [x] 4.2 Run `./gradlew spotlessApply`, `./gradlew detekt` and `./gradlew test`. Verify all three pass.
- [ ] 4.3 Run `./gradlew connectedAndroidTest` on a device and walk through home, drawings, canvas, painting detail, parents and the force update dialog. Verify all pass and that no screen shows an emoji.

## Workflow follow-up

- Branch from `devel` as `feature/rethink-visual-language`; the pull request targets `devel`.
- Archive the change after review.
