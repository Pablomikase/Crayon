# Tasks

## 1. Setup

- [x] 1.1 Create `bugfix/home-entry-animation-clipping` from `devel`; verify with `git branch --show-current`
- [x] 1.2 Add Compose UI test dependencies to `feature/home`; verify `./gradlew :feature:home:assembleDebugAndroidTest` succeeds

## 2. Section entrance

- [x] 2.1 Extract a stateless Home content composable that can be tested without Koin; verify the module compiles and Home looks unchanged
- [x] 2.2 Write failing UI tests (paused clock) for: no overlapping section bounds, stable resting positions, hidden sections ignoring taps, no replay after state restoration; verify they fail for the expected reasons
- [x] 2.3 Replace `AnimatedVisibility` with the layer-based entrance modifier described in design.md; verify the tests from 2.2 pass
- [x] 2.4 Remove the unused `sectionEnter()`; verify `./gradlew build` succeeds

## 3. Categories layout

- [x] 3.1 Write failing unit tests for splitting categories into rows with 2, 3 and 4 columns, including an incomplete last row
- [x] 3.2 Replace `LazyVerticalGrid` with `Column` and `Row`; verify the unit tests pass and a UI test shows equal card widths in the last row

## 4. Integration checks

- [x] 4.1 Verify existing Home analytics events still fire (no new events) using the Firebase debug view or logs
- [x] 4.2 Run `./gradlew spotlessApply`, `./gradlew detekt` and `./gradlew test`; all pass
- [x] 4.4 Fade sections offscreen with enlarged layer bounds; verify on a recording that no shadow shows through a card while fading
- [x] 4.5 Size the category emoji in dp; verify a UI test with font scale 2 reports no clipped emoji
- [x] 4.3 Record Home opening on a device or emulator; verify no sliced elements and complete shadows on every category row, in portrait and landscape
