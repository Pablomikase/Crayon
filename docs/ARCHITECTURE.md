# Architecture

This document describes the architecture of the Crayon Android application.

## Project Overview

**Crayon** is an Android drawing/painting application built with **Jetpack Compose** following **Clean Architecture** principles. The app allows users to create drawings using various tools (pencil, eraser, etc.) and manage their artwork through a gallery interface.

### Architecture Philosophy

- **Single Activity Architecture** with Compose Navigation
- **Modular by Feature** - Each feature is an independent module
- **Clean Architecture** with Domain, Data, and Presentation layers
- **Unidirectional Data Flow** with MVVM pattern
- **Dependency Inversion** - Modules depend on abstractions, not implementations

### Target Audience

**Crayon is designed for children** who may not yet be able to read. The app prioritizes:
- **Visual feedback** over text-based messages
- **Intuitive interactions** that don't require reading instructions
- **Playful animations** that provide clear cause-and-effect feedback
- **Emoji-first communication** for universal understanding

All UX decisions should consider this audience and avoid relying on text comprehension.

---

## Clean Architecture Layers

The application follows Clean Architecture principles with three main layers:

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                        │
│                    (feature modules)                         │
│  - Composables                                              │
│  - ViewModels                                               │
│  - UI State                                                 │
└───────────────────────┬─────────────────────────────────────┘
                        │ depends on
                        ▼
┌─────────────────────────────────────────────────────────────┐
│                     Domain Layer                             │
│                  (domain modules)                            │
│  - Entities (PaintingUI, DrawingUI)                         │
│  - Repository Interfaces (PaintingDataSource, etc.)         │
│  - Pure Kotlin (no Android)                                 │
└───────────────────────┬─────────────────────────────────────┘
                        │ implemented by
                        ▼
┌─────────────────────────────────────────────────────────────┐
│                      Data Layer                              │
│                  (app/database, data/network)                │
│  - Repository Implementations                                │
│  - Room Database                                             │
│  - Network API                                               │
└─────────────────────────────────────────────────────────────┘
```

---

## 1. Domain Layer (`:domain:*`)

**Purpose**: Business logic and entities (Pure Kotlin, no Android dependencies)

**Modules**:
- `:domain:painting` - Painting entities and contracts
- `:domain:drawing` - Drawing entities and contracts
- `:domain:sync` - Sync entities and contracts

**Key Characteristics**:
- Pure Kotlin modules (no Android framework)
- Defines data source interfaces (contracts)
- Contains domain entities
- No dependencies on other layers

**Example**:
```kotlin
// domain/painting/data/PaintingDataSource.kt
interface PaintingDataSource {
    suspend fun getAllPaintings(): Flow<List<PaintingUI>>
    suspend fun savePainting(painting: PaintingUI)
}
```

---

## 2. Data Layer (`app/database/`, `data/network`)

**Purpose**: Data access implementations (Room, repositories, network)

**Location**:
- `app/database/` - Local persistence (Room)
- `data/network/` - Remote data source (Retrofit)

**Key Files**:
- `CrayonDataBase.kt` - Room database definition
- `CrayonDAO.kt` - Data Access Object (async with Flow and suspend)
- `repository/PaintingLocalRepository.kt` - Implements `PaintingDataSource`
- `repository/DrawingLocalRepositoryImpl.kt` - Implements `DrawingLocalDataSource`

**Key Characteristics**:
- Implements domain interfaces
- Room database with **NO** `.allowMainThreadQueries()`
- All operations are async (suspend functions or Flow)
- Repository pattern for data access

**Example**:
```kotlin
class PaintingLocalRepository(
    private val crayonDAO: CrayonDAO
): PaintingDataSource {
    override suspend fun getAllPaintings(): Flow<List<PaintingUI>> {
        return crayonDAO.getPaintings().map { it.map { painting -> painting.asUIModel() } }
    }
}
```

---

## 3. Presentation Layer (`:feature:*`)

**Purpose**: UI and presentation logic for specific features

**Modules**:
- `:feature:dashboard` - Main dashboard with bottom navigation, displays drawings and paintings
- `:feature:home` - Home screen with carousels
- `:feature:paintingcanvas` - Drawing canvas for creating and editing artwork
- `:feature:paintings` - Gallery view of completed paintings organized by categories
- `:feature:paintingdetail` - Full-screen detail view of individual paintings
- `:feature:common` - Shared UI components, theme, and utilities
- `:feature:notifications` - Firebase Cloud Messaging service + runtime permission flow

**Key Characteristics**:
- Uses convention plugin: `pdaa.android.feature`
- Contains Composables and ViewModels
- Depends on domain modules for contracts
- Uses Koin for ViewModel injection
- Each feature is independently navigable

**Example Structure**:
```kotlin
// feature/paintingcanvas/CanvasScreen.kt
@Composable
fun CanvasScreen(
    drawing: Drawing,
    onNavigateBack: () -> Unit,
    editorViewModel: EditorViewModel = koinViewModel { parametersOf(drawing) }
) { /* ... */ }
```

---

## 4. App Module (`:app`)

**Purpose**: Application orchestration, navigation, and DI setup

**Responsibilities**:
- MainActivity with Compose Navigation
- Dependency Injection setup (Koin)
- Database implementation
- Navigation graph configuration

**Key Files**:
- `MainActivity.kt` - Single Activity with NavHost
- `CrayonApp.kt` - Application class with Koin modules

**See also**: [app/README.md](../app/README.md) for implementation details

---

## Data Flow

The application follows a unidirectional data flow pattern:

```
User Interaction
     │
     ▼
[Composable] ──event──> [ViewModel]
     ▲                        │
     │                        │ viewModelScope.launch
     │                        ▼
     │                  [Repository Interface] (domain)
     │                        │
     │                        │ implements
     │                        ▼
     │                  [Repository Impl] (data)
     │                        │
     │                        ▼
     │                  [Room DAO / Network API]
     │                        │
     │                        ▼
     │                  [Database / Backend]
     │                        │
     └────────StateFlow/Flow──┘
```

1. **User Interaction**: User taps a button in a Composable
2. **Event**: Composable calls ViewModel method
3. **Business Logic**: ViewModel processes event using repository interface
4. **Data Access**: Repository implementation fetches/saves data via Room/Network
5. **State Update**: ViewModel updates StateFlow/Flow
6. **UI Recomposition**: Composable observes state and recomposes

---

## Module Dependency Rules

These rules ensure proper separation of concerns and prevent circular dependencies:

```
✅ ALLOWED:
feature -> domain
feature -> feature:common
app -> feature
app -> domain
data -> domain

❌ FORBIDDEN:
domain -> feature
domain -> app
domain -> data
feature -> app
feature -> data (use domain interfaces instead)
```

**Why these rules?**
- **Domain independence**: Domain layer is pure Kotlin, has no Android/UI dependencies
- **Testability**: Domain logic can be tested without Android framework
- **Flexibility**: Can swap data sources (Room → Realm) without touching domain
- **Scalability**: New features can be added as independent modules

---

## Key Architectural Decisions

### Why Single Activity Architecture?
- Simplified navigation with Compose Navigation
- Better state management across screens
- Easier deep linking and back stack management
- Recommended by Google for Compose apps

### Why Clean Architecture?
- Clear separation of concerns
- Testable business logic (domain layer)
- Flexibility to change data sources or UI framework
- Scalable for team collaboration

### Why Koin (not Hilt/Dagger)?
- Simpler setup with Kotlin DSL
- No annotation processing (faster builds)
- Lightweight and easy to understand
- Sufficient for app's current complexity

### Why Room (not other databases)?
- Official Android persistence library
- Compile-time SQL verification
- Built-in Flow support for reactive queries
- Excellent integration with coroutines

### Why Modular by Feature?
- Independent feature development
- Faster build times (Gradle caching)
- Easier code ownership in teams
- Clear feature boundaries

---

## See Also

- [MODULES.md](MODULES.md) - Detailed description of all modules
- [DATA_PERSISTENCE.md](DATA_PERSISTENCE.md) - Room database and repositories
- [NAVIGATION_AND_STATE.md](NAVIGATION_AND_STATE.md) - Navigation and state management
- [../app/README.md](../app/README.md) - App module implementation