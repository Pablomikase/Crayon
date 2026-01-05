# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## About Crayon

**Crayon** is an Android drawing/painting application built with **Jetpack Compose** following **Clean Architecture** principles. The app allows users to create drawings using various tools (pencil, eraser, etc.) and manage their artwork through a gallery interface.

**Tech Stack**: Jetpack Compose • Material 3 Expressive • Room • Koin • Firebase Analytics • Gradle Kotlin DSL

### Target Audience

**Crayon is designed for children** who may not yet be able to read. The app prioritizes:
- **Visual feedback** over text-based messages
- **Intuitive interactions** that don't require reading instructions
- **Playful animations** that provide clear cause-and-effect feedback
- **Emoji-first communication** for universal understanding

All UX decisions should consider this audience and avoid relying on text comprehension.

---

## Quick Start

### Common Build Commands

```bash
# Build the project
./gradlew build

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Generate code coverage report
./gradlew jacocoTestReport

# Clean build
./gradlew clean

# Install debug APK
./gradlew installDebug
```

**See**: [docs/BUILD_SYSTEM.md](docs/BUILD_SYSTEM.md) for more commands and troubleshooting

---

## Documentation

Documentation is organized in two levels: **thematic docs** in `/docs/` and **module-specific docs** as README.md files.

### Thematic Documentation (/docs/)

| Document | Description |
|----------|-------------|
| **[ARCHITECTURE.md](docs/ARCHITECTURE.md)** | Clean Architecture, layers, data flow, architectural decisions |
| **[MODULES.md](docs/MODULES.md)** | Detailed description of all 12 modules with dependencies |
| **[BUILD_SYSTEM.md](docs/BUILD_SYSTEM.md)** | Gradle commands, convention plugins, troubleshooting |
| **[UI_DESIGN_SYSTEM.md](docs/UI_DESIGN_SYSTEM.md)** | Material 3 Expressive, theming, visual feedback patterns |
| **[NAVIGATION_AND_STATE.md](docs/NAVIGATION_AND_STATE.md)** | Compose Navigation, state management patterns |
| **[DATA_PERSISTENCE.md](docs/DATA_PERSISTENCE.md)** | Room database, repositories, sync strategy |
| **[TESTING.md](docs/TESTING.md)** | Unit tests, UI tests, code coverage, testing strategy |
| **[DEVELOPMENT_GUIDE.md](docs/DEVELOPMENT_GUIDE.md)** | Adding features, Firebase Analytics, code quality guidelines |

### Module-Specific Documentation (README.md)

Each module has its own README.md with implementation details:

#### App & Build
- **[app/README.md](app/README.md)** - MainActivity, NavHost, Room database, DI setup
- **[build-logic/README.md](build-logic/README.md)** - Convention plugins implementation

#### Feature Modules (UI)
- **[feature/common/README.md](feature/common/README.md)** - Shared UI components, Material 3 theme
- **[feature/dashboard/README.md](feature/dashboard/README.md)** - Main dashboard with bottom navigation
- **[feature/home/README.md](feature/home/README.md)** - Home screen with carousels
- **[feature/paintingcanvas/README.md](feature/paintingcanvas/README.md)** - Drawing canvas, MagnifierView, feedback
- **[feature/paintingdetail/README.md](feature/paintingdetail/README.md)** - Painting detail full-screen view
- **[feature/paintings/README.md](feature/paintings/README.md)** - Paintings gallery with categories

#### Domain Modules (Business Logic)
- **[domain/drawing/README.md](domain/drawing/README.md)** - Drawing entities and contracts
- **[domain/painting/README.md](domain/painting/README.md)** - Painting entities and contracts
- **[domain/sync/README.md](domain/sync/README.md)** - Sync entities and contracts

#### Data Modules
- **[data/network/README.md](data/network/README.md)** - Retrofit API, DTOs, mappers

---

## Technology Stack

| Category | Technology |
|----------|-----------|
| **UI** | Jetpack Compose, Material 3 Expressive |
| **Architecture** | MVVM, Clean Architecture, Multi-module |
| **Navigation** | Compose Navigation (Single Activity) |
| **DI** | Koin |
| **Database** | Room (with Flow, suspend) |
| **Async** | Kotlin Coroutines, Flow |
| **Image Loading** | Coil (AsyncImage, SVG support), Glide |
| **Analytics** | Firebase Analytics, Crashlytics |
| **Animations** | Lottie, Compose Animations |
| **Build** | Gradle Kotlin DSL, Convention Plugins |
| **Testing** | JUnit, MockK, Turbine, Compose UI Testing, Jacoco |

---

## Module Structure

The project has **12 modules** organized by architectural layers:

```
Crayon/
├── app/                              # Application module (orchestration)
├── feature/                          # Feature modules (6)
│   ├── common/                       # Shared UI components, theme
│   ├── dashboard/                    # Main dashboard with bottom nav
│   ├── home/                         # Home screen
│   ├── paintingcanvas/               # Drawing canvas
│   ├── paintingdetail/               # Painting detail view
│   └── paintings/                    # Paintings gallery
├── domain/                           # Domain modules (3)
│   ├── drawing/                      # Drawing entities & contracts
│   ├── painting/                     # Painting entities & contracts
│   └── sync/                         # Sync entities & contracts
├── data/                             # Data modules (1)
│   └── network/                      # Remote API, DTOs
└── build-logic/                      # Build configuration (1)
    └── convention/                   # Gradle convention plugins
```

**See**: [docs/MODULES.md](docs/MODULES.md) for detailed module descriptions

---

## Module Dependency Rules

**ALLOWED** ✅:
```
feature -> domain
feature -> feature:common
app -> feature
app -> domain
data -> domain
```

**FORBIDDEN** ❌:
```
domain -> feature
domain -> app
domain -> data
feature -> app
feature -> data (use domain interfaces instead)
```

**Why?**
- **Domain independence**: Pure Kotlin, no Android/UI dependencies
- **Testability**: Domain logic testable without Android framework
- **Flexibility**: Can swap data sources without touching domain
- **Scalability**: Features are independent modules

**See**: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for architectural principles

---

## Common Pitfalls to Avoid

1. ❌ Don't use `var` in data classes - use `val` and `copy()`
2. ❌ Don't depend on concrete implementations - use interfaces
3. ❌ Don't put business logic in Composables - use ViewModels
4. ❌ Don't access Room database on main thread - use `suspend` or `Flow`
5. ❌ Don't create circular module dependencies
6. ❌ Don't mix Spanish and English in code/comments
7. ❌ Don't leave unused imports in files - use "Optimize Imports"
8. ❌ Don't use `rememberSaveable` with non-serializable objects
9. ❌ Don't skip Firebase Analytics events when adding new features
10. ❌ Don't use fully qualified names - always use `import` statements

**See**: [docs/DEVELOPMENT_GUIDE.md](docs/DEVELOPMENT_GUIDE.md#common-pitfalls-to-avoid)

---

## Quick Reference

### Navigation Routes

| Route | Parameters | Destination |
|-------|------------|-------------|
| `dashboard` | None | Main screen (start destination) |
| `canvas/{drawingIndex}` | `drawingIndex: Int` | Drawing canvas |
| `painting/{paintingId}` | `paintingId: String` | Painting detail |

**See**: [docs/NAVIGATION_AND_STATE.md](docs/NAVIGATION_AND_STATE.md)

### State Management Patterns

**Sealed Classes** (mutually exclusive states):
```kotlin
sealed class PaintingDetailState {
    data object Loading : PaintingDetailState()
    data class Success(val painting: PaintingUI) : PaintingDetailState()
    data class Error(val message: String) : PaintingDetailState()
}
```

**Data Classes** (combinable states):
```kotlin
data class DrawingListState(
    val data: List<DrawingUI> = listOf(),
    val error: String = "",
    val isLoading: Boolean = false
)
```

**See**: [docs/NAVIGATION_AND_STATE.md](docs/NAVIGATION_AND_STATE.md#state-management-patterns)

### Firebase Analytics

**IMPORTANT**: Always add analytics events when adding new features.

```kotlin
analytics.logEvent("drawing_saved") {
    param("drawing_type", "cat")
    param("stroke_count", 50L)
}
```

**See**: [docs/DEVELOPMENT_GUIDE.md](docs/DEVELOPMENT_GUIDE.md#firebase-analytics)

---

## Resources

- **Architecture Guide**: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
- **Material 3 Design**: https://m3.material.io/
- **Compose Guidelines**: https://developer.android.com/jetpack/compose
- **Koin Documentation**: https://insert-koin.io/
- **Room Documentation**: https://developer.android.com/training/data-storage/room

---

**Last Updated**: January 2026 - Documentation reorganized into modular structure