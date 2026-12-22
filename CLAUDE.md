# CLAUDE.md

Guidance for Claude Code working in this repository. Keep this file lean —
load detailed docs on demand from `/docs/` and module READMEs.

## About Crayon

**Crayon** is an Android drawing/painting app built with **Jetpack Compose**
and **Clean Architecture**. Children (often pre-readers) create drawings from
SVG templates or a blank canvas, and browse their gallery.

**Tech**: Jetpack Compose · Material 3 Expressive · Room · Koin · Retrofit ·
Firebase (Analytics, Crashlytics, Messaging) · WorkManager · Lottie ·
Gradle Kotlin DSL with convention plugins.

### Audience-driven UX

Designed for **non-readers**. In the **child-facing** UI always prefer visual
feedback (drawings, icons) and calm animation over text, with one signal per
concept and no emoji as interface — it must work without reading.

**Exception — parent/adult surfaces** (Parent Zone, notifications, settings):
these are read by adults, so use **normal, readable text** and keep emoji to a
minimum (a single functional icon at most). Don't over-use emoji or rely on it
as the primary signal here. Precedents: phone notifications and the parents area
both had to be corrected toward plain text.

---

## Quick Start

```bash
./gradlew build                  # Build
./gradlew test                   # Unit tests
./gradlew connectedAndroidTest   # Instrumented tests (needs device)
./gradlew jacocoTestReport       # Coverage report
./gradlew installDebug           # Install debug APK
```

More commands and troubleshooting → [docs/BUILD_SYSTEM.md](docs/BUILD_SYSTEM.md)

---

## Documentation Index (load on demand)

Pick the doc that matches the task — do **not** read everything up front.

| Topic | Doc |
|-------|-----|
| Architectural layers, data flow, decisions | [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) |
| Module list, dependencies, graph | [docs/MODULES.md](docs/MODULES.md) |
| Gradle commands, convention plugins | [docs/BUILD_SYSTEM.md](docs/BUILD_SYSTEM.md) |
| Material 3 theme, visual feedback patterns | [docs/UI_DESIGN_SYSTEM.md](docs/UI_DESIGN_SYSTEM.md) |
| Brand identity, voice/tone, palette canon | [docs/BRANDING.md](docs/BRANDING.md) |
| Design tokens (color/type/shape) reference | [docs/DESIGN_TOKENS.md](docs/DESIGN_TOKENS.md) |
| Compose Navigation, state patterns | [docs/NAVIGATION_AND_STATE.md](docs/NAVIGATION_AND_STATE.md) |
| Room DB, repositories, sync, soft-delete | [docs/DATA_PERSISTENCE.md](docs/DATA_PERSISTENCE.md) |
| Tests, coverage, TDD strategy | [docs/TESTING.md](docs/TESTING.md) |
| Adding features, analytics, Git-Flow | [docs/DEVELOPMENT_GUIDE.md](docs/DEVELOPMENT_GUIDE.md) |
| CI/CD pipeline, GitHub Actions, branch protection | [docs/CI_CD.md](docs/CI_CD.md) |
| Product roadmap & philosophy | [docs/ROADMAP.md](docs/ROADMAP.md) |

**Per-module READMEs** (open only when working in that module):
- App: [app/README.md](app/README.md)
- Build: [build-logic/README.md](build-logic/README.md)
- Features: [common](feature/common/README.md) ·
  [dashboard](feature/dashboard/README.md) ·
  [home](feature/home/README.md) ·
  [paintingcanvas](feature/paintingcanvas/README.md) ·
  [paintingdetail](feature/paintingdetail/README.md) ·
  [paintings](feature/paintings/README.md) ·
  [notifications](feature/notifications/README.md)
- Domain: [drawing](domain/drawing/README.md) ·
  [painting](domain/painting/README.md) ·
  [sync](domain/sync/README.md)
- Data: [data/network/README.md](data/network/README.md)

---

## Module Map (13 modules)

```
app/                  # Single Activity, NavHost, DI, Room DB, sync
feature/              # 7 UI modules
  common              # theme, components, AnalyticsManager, utils
  dashboard           # bottom nav (HOME / DRAWINGS / PAINTINGS)
  home                # carousels (new + suggestions)
  paintingcanvas      # drawing canvas + tools + magnifier
  paintingdetail      # full-screen painting view
  paintings           # gallery grouped by category
  notifications       # FCM messaging + permission flow
domain/               # 3 pure-Kotlin modules (no Android)
  drawing             # Drawing/DrawingUI/BlankDrawing + repo contracts
  painting            # PaintingUI + UserPreferences + repo contracts
  sync                # SyncResult/Status, Manifest, RemoteDrawing + contracts
data/network          # Retrofit API, DTOs, mappers
build-logic/convention# Gradle convention plugins
```

Detail and dependency graph → [docs/MODULES.md](docs/MODULES.md)

---

## Module Dependency Rules

```
✅  feature → domain        feature → feature:common
    app → feature           app → domain
    data → domain
❌  domain → anything       feature → app    feature → data
```

Domain stays pure Kotlin → testable, swappable, no Android coupling.
Rationale → [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)

---

## Common Pitfalls

1. ❌ `var` in data classes — use `val` + `copy()`
2. ❌ Depending on concrete repos — depend on interfaces
3. ❌ Business logic in Composables — push to ViewModels
4. ❌ Room on the main thread — `suspend` or `Flow` only
5. ❌ Circular module deps
6. ❌ Mixing Spanish and English in code/comments
7. ❌ Unused imports / fully qualified names — always `import`
8. ❌ `rememberSaveable` with non-serializable objects
9. ❌ Skipping Firebase Analytics events for new features

More → [docs/DEVELOPMENT_GUIDE.md](docs/DEVELOPMENT_GUIDE.md#common-pitfalls-to-avoid)

---

## Navigation Routes (quick ref)

| Route | Param | Destination |
|-------|-------|-------------|
| `dashboard` | — | Start: bottom nav (HOME / DRAWINGS / PAINTINGS) |
| `canvas/blank` | — | Drawing canvas with no template |
| `canvas/{drawingIndex}` | `Int` | Canvas with selected template (handles remote download) |
| `painting/{paintingId}` | `String` | Painting detail |

Implementation → [docs/NAVIGATION_AND_STATE.md](docs/NAVIGATION_AND_STATE.md)

---

## Firebase Analytics

**Always** add events for new user-facing features. Naming: `snake_case`,
prefixed by feature, ≤ 40 chars.

```kotlin
analytics.logEvent("drawing_saved") {
    param("drawing_type", "cat")
    param("stroke_count", 50L)
}
```

Catalog and conventions → [docs/DEVELOPMENT_GUIDE.md](docs/DEVELOPMENT_GUIDE.md#firebase-analytics)

---

## Development Workflows

### Feature Development (TDD)

Use `/feature <name>`. Branches from `devel`, follows Red/Green/Refactor.
Test ratio: **70% unit / 20% integration / 10% UI**.

### Bug Fixes

Use `/bugfix <name>`. Branches from `devel`, investigates root cause,
writes regression test first, then applies minimal fix.

### Code Quality

Use `/quality` (or `/quality fix` to auto-format). Runs all checks locally.

```bash
./gradlew spotlessApply   # Auto-fix formatting (ktlint)
./gradlew detekt          # Static analysis
./gradlew codeQuality     # All checks combined
```

Detekt and Spotless are configured via convention plugins — every module
gets them automatically. Config: `config/detekt/detekt.yml`.

### Branch Naming

| Type | Pattern | Example |
|------|---------|---------|
| Feature | `feature/short-description` | `feature/mirror-mode` |
| Bug fix | `bugfix/issue-description` | `bugfix/42-canvas-crash` |
| Hotfix | `hotfix/description` | `hotfix/save-corruption` |
| Release | `release/version` | `release/1.8.0` |

Branches are created from `devel`. PRs target `devel`.
`main` receives merges from `devel` for releases only.

CI runs automatically on PRs → [docs/CI_CD.md](docs/CI_CD.md)
