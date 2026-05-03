# Modules

This document provides a comprehensive overview of all modules in the Crayon project.

## Module Overview

The project follows a **multi-module architecture** organized by layers and features:

| Module | Type | Purpose | Convention Plugin |
|--------|------|---------|-------------------|
| `:app` | Application | Orchestration, navigation, database, DI | `pdaa.android.application.compose` |
| `:feature:common` | Feature (Shared) | Shared UI components, theme, utilities | `pdaa.android.library.compose` |
| `:feature:dashboard` | Feature | Main screen with bottom navigation | `pdaa.android.feature` |
| `:feature:home` | Feature | Home screen with carousels | `pdaa.android.feature` |
| `:feature:paintingcanvas` | Feature | Drawing canvas for creating artwork | `pdaa.android.feature` |
| `:feature:paintingdetail` | Feature | Full-screen painting detail view | `pdaa.android.feature` |
| `:feature:paintings` | Feature | Paintings gallery | `pdaa.android.feature` |
| `:feature:notifications` | Feature | FCM messaging + notification permission flow | `pdaa.android.library.compose` |
| `:domain:painting` | Domain | Painting + UserPreferences entities and contracts | `pdaa.jvm.library` |
| `:domain:drawing` | Domain | Drawing entities and contracts | `pdaa.jvm.library` |
| `:domain:sync` | Domain | Sync entities and contracts | `pdaa.jvm.library` |
| `:data:network` | Data | Remote API, DTOs, network layer | `pdaa.jvm.retrofit` |
| `:build-logic:convention` | Build | Gradle convention plugins | N/A (build module) |

**Total**: 13 modules (1 app + 7 features + 3 domain + 1 data + 1 build-logic)

---

## App Module (`:app`)

**Purpose**: Application orchestration, navigation, and DI setup

**Location**: `app/`

### Key Files

| File/Directory | Purpose |
|---------------|---------|
| `MainActivity.kt` | Single Activity with NavHost |
| `CrayonApp.kt` | Application class with Koin modules |
| `database/CrayonDatabase.kt` | Room database definition |
| `database/CrayonDAO.kt` | Data Access Object |
| `database/repository/` | Repository implementations |
| `di/` | Koin dependency injection modules |
| `sync/` | Sync manager and workers |

### Dependencies

**Project Modules**:
- All `:feature:*` modules
- All `:domain:*` modules
- `:data:network`

**External Libraries**:
- Jetpack Compose
- Compose Navigation
- Room
- Koin
- Firebase (Analytics, Crashlytics)

**See**: [app/README.md](../app/README.md)

---

## Feature Modules

### `:feature:common`

**Purpose**: Shared UI components, theme, and utilities

**Location**: `feature/common/`

**Key Files**:
- `theme/Theme.kt` - CrayonTheme provider
- `theme/Color.kt` - Color scheme
- `theme/Type.kt` - Typography scale
- `theme/Shape.kt` - Shape system
- `components/` - Reusable UI components
- `analytics/AnalyticsManager.kt` - Firebase Analytics wrapper

**Dependencies**:
- Material3
- Jetpack Compose
- Firebase Analytics

**See**: [feature/common/README.md](../feature/common/README.md)

---

### `:feature:dashboard`

**Purpose**: Main dashboard with bottom navigation

**Location**: `feature/dashboard/`

**Key Files**:
- `ui/Dashboard.kt` - Main screen with Scaffold
- `ui/DashboardViewModel.kt` - State management
- `ui/bottomBarNavigation/DashboardBottomNavigation.kt` - Bottom nav component
- `ui/drawings/DrawingsCatalog.kt` - Drawings tab content
- `ui/stateEntities/DrawingListState.kt` - UI state models

**Dependencies**:
- `:feature:common`
- `:domain:drawing`
- `:domain:painting`
- Compose Navigation
- Koin

**See**: [feature/dashboard/README.md](../feature/dashboard/README.md)

---

### `:feature:home`

**Purpose**: Home screen with carousels (new drawings, suggestions)

**Location**: `feature/home/`

**Key Files**:
- `HomeScreen.kt` - Main home screen
- `HomeViewModel.kt` - State management

**Dependencies**:
- `:feature:common`
- `:domain:drawing`
- Koin

**See**: [feature/home/README.md](../feature/home/README.md)

---

### `:feature:paintingcanvas`

**Purpose**: Drawing canvas for creating and editing artwork

**Location**: `feature/paintingcanvas/`

**Key Files**:
- `CanvasScreen.kt` - Main canvas screen
- `DrawingDesk.kt` - Canvas composable
- `EditorViewModel.kt` - Drawing logic
- `data/EditorState.kt` - Immutable canvas state
- `data/EditorEvent.kt` - User interaction events
- `data/EditorTool.kt` - Tool configurations
- `magnifier/MagnifierView.kt` - 2x zoom view
- `colorPalete/` - Color palette components
- `paintcreator/` - Drawing tool components

**Dependencies**:
- `:feature:common`
- `:domain:drawing`
- `:domain:painting`
- Coil (for SVG loading)
- Lottie (for animations)
- Koin

**See**: [feature/paintingcanvas/README.md](../feature/paintingcanvas/README.md)

---

### `:feature:paintingdetail`

**Purpose**: Full-screen detail view of individual paintings

**Location**: `feature/paintingdetail/`

**Key Files**:
- `PaintingDetailScreen.kt` - Full-screen painting view
- `PaintingDetailViewModel.kt` - State management

**Dependencies**:
- `:feature:common`
- `:domain:painting`
- Coil (for image loading)
- Koin

**See**: [feature/paintingdetail/README.md](../feature/paintingdetail/README.md)

---

### `:feature:paintings`

**Purpose**: Gallery view of completed paintings organized by categories

**Location**: `feature/paintings/`

**Key Files**:
- `PaintingsScreen.kt` - Main gallery screen
- `PaintingsViewModel.kt` - State from database
- `PaintingCard.kt` - Individual painting card
- `CategoryHeader.kt` - Expandable category headers

**Dependencies**:
- `:feature:common`
- `:domain:painting`
- Coil (for image loading)
- Koin

**See**: [feature/paintings/README.md](../feature/paintings/README.md)

---

### `:feature:notifications`

**Purpose**: Firebase Cloud Messaging service and runtime notification permission flow

**Location**: `feature/notifications/`

**Key Files**:
- `CrayonMessagingService.kt` - `FirebaseMessagingService` for push messages
- `NotificationHelper.kt` - Channel creation, FCM topic subscription, posting notifications
- `NotificationPermissionManager.kt` - Decides when to ask for `POST_NOTIFICATIONS` (first-launch vs save-reminder, persisted via `UserPreferencesDataSource`)
- `NotificationPermissionRequest.kt` - Compose-based rationale dialog (legacy SharedPreferences flow)

**Dependencies**:
- `:domain:painting` (for `UserPreferencesDataSource`)
- Firebase BOM + Firebase Messaging
- Activity Compose (permission launcher)
- Timber

**See**: [feature/notifications/README.md](../feature/notifications/README.md)

---

## Domain Modules (Pure Kotlin)

### `:domain:painting`

**Purpose**: Painting + user-preferences entities and repository contracts

**Location**: `domain/painting/`

**Key Files**:
- `entity/PintingUI.kt` - `PaintingUI` entity (id, name, dimensions, aspect ratio, paths, version, createdAt)
- `entity/UserPreferences.kt` - `firstLaunchCompleted`, `drawingSaveCount`, `lastNotificationPromptSaveCount`
- `data/PaintingDataSource.kt` - CRUD + soft-delete + cleanup contract
- `data/UserPreferencesDataSource.kt` - Reads/updates user preferences

**Dependencies**: None (pure Kotlin)

**See**: [domain/painting/README.md](../domain/painting/README.md)

---

### `:domain:drawing`

**Purpose**: Drawing entities and repository contracts

**Location**: `domain/drawing/`

**Key Files**:
- `entity/Drawing.kt` - Drawing entity
- `entity/DrawingUI.kt` - UI-friendly drawing model
- `entity/BlankDrawing.kt` - Factory for the no-template canvas
- `entity/DrawingDownloadState.kt` - Download state
- `data/DrawingLocalDataSource.kt` - Local storage contract
- `data/DrawingCatalogRepository.kt` - Catalog contract
- `data/DrawingDownloadManager.kt` - Download contract

**Dependencies**: None (pure Kotlin)

**See**: [domain/drawing/README.md](../domain/drawing/README.md)

---

### `:domain:sync`

**Purpose**: Sync entities and contracts

**Location**: `domain/sync/`

**Key Files**:
- `entity/SyncResult.kt` - Sync result (success / partial / failure)
- `entity/SyncStatus.kt` - Per-drawing sync status
- `entity/DrawingCategory.kt` - Category grouping
- `entity/DrawingManifest.kt` - Top-level manifest model
- `entity/RemoteDrawing.kt` - Remote drawing metadata
- `data/DrawingSyncManager.kt` - Sync orchestration contract
- `data/ManifestDataSource.kt` - Manifest fetch contract
- `data/RemoteDrawingDataSource.kt` - Remote download contract

**Dependencies**: None (pure Kotlin)

**See**: [domain/sync/README.md](../domain/sync/README.md)

---

## Data Module

### `:data:network`

**Purpose**: Remote API client, DTOs, and network layer

**Location**: `data/network/`

**Key Files**:
- `api/CrayonBackendApi.kt` - Retrofit interface (`getManifest`, `downloadDrawing(@Url)`, `downloadThumbnail(@Url)`)
- `dto/ManifestDTO.kt` - Manifest data transfer object
- `dto/DrawingDTO.kt` - Drawing DTO
- `dto/CategoryDTO.kt` - Category DTO
- `mappers/DtoMappers.kt` - DTO → Domain mappers

**Dependencies**:
- `:domain:drawing`
- `:domain:sync`
- Retrofit + OkHttp
- kotlinx.serialization (JSON)

**See**: [data/network/README.md](../data/network/README.md)

---

## Build Logic Module

### `:build-logic:convention`

**Purpose**: Gradle convention plugins for standardized configuration

**Location**: `build-logic/convention/`

**Convention Plugins**:
- `AndroidApplicationConventionPlugin.kt`
- `AndroidApplicationComposeConventionPlugin.kt`
- `AndroidLibraryConventionPlugin.kt`
- `AndroidLibraryComposeConventionPlugin.kt`
- `AndroidFeatureConventionPlugin.kt`
- `AndroidFirebaseConventionPlugin.kt`
- `AndroidKoinConventionPlugin.kt`
- `AndroidRoomConventionPlugin.kt`
- `AndroidTestConventionPlugin.kt`
- `AndroidLintConventionPlugin.kt`
- `JvmLibraryConventionPlugin.kt`
- `JvmRetrofitConventionPlugin.kt`
- `JacocoConventionPlugin.kt`

**See**: [build-logic/README.md](../build-logic/README.md)

---

## Module Dependency Graph

```
:app
├─> :feature:dashboard      ──> :feature:common, :domain:drawing, :domain:painting
├─> :feature:home           ──> :feature:common, :domain:drawing
├─> :feature:paintingcanvas ──> :feature:common, :domain:drawing, :domain:painting
├─> :feature:paintingdetail ──> :feature:common, :domain:painting
├─> :feature:paintings      ──> :feature:common, :domain:painting
├─> :feature:notifications  ──> :domain:painting (UserPreferencesDataSource)
├─> :feature:common
├─> :domain:painting
├─> :domain:drawing
├─> :domain:sync
└─> :data:network           ──> :domain:drawing, :domain:sync
```

---

## Module Directory Structure

```
Crayon/
├── app/                              # Application module
│   ├── database/                     # Room database
│   ├── di/                           # Dependency injection
│   └── sync/                         # Sync logic
│
├── feature/                          # Feature modules
│   ├── common/                       # Shared UI
│   ├── dashboard/                    # Dashboard
│   ├── home/                         # Home screen
│   ├── paintingcanvas/               # Drawing canvas
│   ├── paintingdetail/               # Painting detail
│   ├── paintings/                    # Paintings gallery
│   └── notifications/                # FCM + permission flow
│
├── domain/                           # Domain modules (pure Kotlin)
│   ├── painting/                     # Painting domain
│   ├── drawing/                      # Drawing domain
│   └── sync/                         # Sync domain
│
├── data/                             # Data modules
│   └── network/                      # Remote data source
│
└── build-logic/                      # Build configuration
    └── convention/                   # Convention plugins
```

---

## Adding a New Module

See [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md#adding-a-new-feature-module)

---

## See Also

- [ARCHITECTURE.md](ARCHITECTURE.md) - Architectural layers and principles
- [BUILD_SYSTEM.md](BUILD_SYSTEM.md) - Convention plugins
- [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md) - Creating new modules