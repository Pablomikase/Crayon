# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Crayon** is an Android drawing/painting application built with **Jetpack Compose** following **Clean Architecture** principles. The app allows users to create drawings using various tools (pencil, eraser, etc.) and manage their artwork through a gallery interface.

### Architecture Philosophy

- **Single Activity Architecture** with Compose Navigation
- **Modular by Feature** - Each feature is an independent module
- **Clean Architecture** with Domain, Data, and Presentation layers
- **Unidirectional Data Flow** with MVVM pattern
- **Dependency Inversion** - Modules depend on abstractions, not implementations

## Build System

The project uses **Gradle with Kotlin DSL** and **custom convention plugins** for standardized configuration across modules.

### Common Commands

```bash
# Build the project
./gradlew build

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Run a specific test class
./gradlew test --tests "com.pdaa.crayon.paintingcanvas.EditorViewModelTest"

# Run instrumented test for specific class
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.pdaa.crayon.ui.DashboardInstrumentedTest

# Generate code coverage report (includes both unit and instrumented tests)
./gradlew jacocoTestReport

# Clean build
./gradlew clean

# Install debug APK
./gradlew installDebug
```

### Build Configuration

- **minSdk**: 24
- **targetSdk**: 36
- **compileSdk**: 36
- **JVM Target**: 11

---

## Module Structure

The project follows a **multi-module architecture** organized by layers and features:

```
Crayon/
├── app/                              # Application module (orchestration)
│   ├── database/                     # Room database implementation
│   │   ├── CrayonDataBase.kt
│   │   ├── CrayonDAO.kt
│   │   ├── models/                   # Database entities
│   │   └── repository/               # Repository implementations
│   └── CrayonApp.kt                  # Application class with DI setup
│
├── feature/                          # Feature modules (UI + Presentation logic)
│   ├── dashboard/                    # Dashboard feature
│   │   ├── ui/
│   │   │   ├── Dashboard.kt
│   │   │   ├── DashboardViewModel.kt
│   │   │   └── stateEntities/        # UI state models
│   │   └── build.gradle.kts          # Uses: pdaa.android.feature
│   │
│   ├── paintingcanvas/               # Drawing canvas feature
│   │   ├── CanvasScreen.kt           # Main canvas screen
│   │   ├── DrawingDesk.kt            # Canvas composable
│   │   ├── EditorViewModel.kt        # Drawing logic ViewModel
│   │   ├── data/                     # Canvas-specific models
│   │   │   ├── EditorEvent.kt
│   │   │   ├── EditorObject.kt
│   │   │   ├── EditorState.kt
│   │   │   └── EditorTool.kt
│   │   ├── paintcreator/             # Drawing components
│   │   └── build.gradle.kts          # Uses: pdaa.android.feature
│   │
│   └── common/                       # Shared UI components
│       ├── theme/
│       └── components/
│
├── domain/                           # Domain layer (business logic)
│   ├── painting/                     # Painting domain
│   │   ├── entity/
│   │   │   └── PaintingUI.kt         # Painting entity
│   │   ├── data/
│   │   │   └── PaintingDataSource.kt # Repository interface
│   │   └── build.gradle.kts          # Pure Kotlin module
│   │
│   └── drawing/                      # Drawing domain
│       ├── entity/
│       │   ├── Drawing.kt
│       │   └── DrawingUI.kt
│       ├── data/
│       │   └── DrawingLocalDataSource.kt
│       └── build.gradle.kts          # Pure Kotlin module
│
└── build-logic/                      # Build configuration
    └── convention/                   # Gradle Convention Plugins
        ├── build.gradle.kts
        └── src/main/java/
            ├── AndroidApplicationConventionPlugin.kt
            ├── AndroidApplicationComposeConventionPlugin.kt
            ├── AndroidLibraryConventionPlugin.kt
            ├── AndroidLibraryComposeConventionPlugin.kt
            ├── AndroidFeatureConventionPlugin.kt
            └── JvmRetrofitConventionPlugin.kt
```

---

## Architecture Layers

### 1. **Domain Layer** (`:domain:*`)

**Purpose**: Business logic and entities (Pure Kotlin, no Android dependencies)

**Modules**:
- `:domain:painting` - Painting entities and contracts
- `:domain:drawing` - Drawing entities and contracts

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

### 2. **Data Layer** (`app/database/`)

**Purpose**: Data access implementations (Room, repositories)

**Location**: `app/database/`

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

### 3. **Feature Layer** (`:feature:*`)

**Purpose**: UI and presentation logic for specific features

**Modules**:
- `:feature:dashboard` - Main gallery interface
- `:feature:paintingcanvas` - Drawing canvas
- `:feature:common` - Shared UI components

**Key Characteristics**:
- Uses convention plugin: `pdaa.android.feature`
- Contains Composables and ViewModels
- Depends on domain modules for contracts
- Uses Koin for ViewModel injection

**Example Structure**:
```kotlin
// feature/paintingcanvas/CanvasScreen.kt
@Composable
fun CanvasScreen(
    drawing: Drawing,
    onNavigateBack: () -> Unit,
    editorViewModel: EditorViewModel = koinViewModel()
) { /* ... */ }
```

---

### 4. **App Module** (`:app`)

**Purpose**: Application orchestration, navigation, and DI setup

**Responsibilities**:
- MainActivity with Compose Navigation
- Dependency Injection setup (Koin)
- Database implementation
- Navigation graph configuration

**Key Files**:
- `MainActivity.kt` - Single Activity with NavHost
- `CrayonApp.kt` - Application class with Koin modules

---

## Convention Plugins

Located in `build-logic/convention/`, these plugins standardize module configuration:

### Available Plugins

| Plugin ID | Purpose | Use Case |
|-----------|---------|----------|
| `pdaa.android.application` | Base Android app | Application module |
| `pdaa.android.application.compose` | App + Compose | Main app with UI |
| `pdaa.android.library` | Android library | Reusable Android modules |
| `pdaa.android.library.compose` | Library + Compose | UI libraries |
| `pdaa.android.feature` | Feature module | Feature modules (includes Compose + Navigation) |
| `pdaa.jvm.retrofit` | Retrofit setup | Network modules |

### Plugin Structure

```kotlin
// AndroidFeatureConventionPlugin.kt
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("pdaa.android.library.compose")

            dependencies {
                add("implementation", project(":feature:common"))
                add("implementation", libs.findLibrary("androidx.navigation.compose").get())
                // ... more feature dependencies
            }
        }
    }
}
```

---

## Dependency Injection (Koin)

**Location**: `app/src/main/java/com/pdaa/crayon/CrayonApp.kt`

### Module Configuration

```kotlin
class CrayonApp : Application() {
    override fun onCreate() {
        super.onCreate()

        val appModule = module {
            // Data Layer
            single { getDataBase(this@CrayonApp).crayonDAO() }
            single { PaintingLocalRepository(get()) as PaintingDataSource }
            single { DrawingLocalRepositoryImpl(get()) as DrawingLocalDataSource }

            // ViewModels
            viewModel {
                EditorViewModel(androidContext(), get())
            }

            viewModel {
                DashboardViewModel(androidContext(), get(), get())
            }
        }

        startKoin {
            androidContext(this@CrayonApp)
            modules(appModule)
        }
    }
}
```

### Key Principles

- ✅ ViewModels injected via `koinViewModel()` in Composables
- ✅ Repositories provided as interfaces (Dependency Inversion)
- ✅ Single source of truth for dependencies

---

## Navigation

**Architecture**: Single Activity with Compose Navigation

**Implementation**: `MainActivity.kt`

```kotlin
NavHost(navController, startDestination = "dashboard") {
    composable("dashboard") {
        Dashboard(
            onNavigateToDrawingDesk = { index ->
                navController.navigate("canvas/$index")
            }
        )
    }

    composable(
        route = "canvas/{drawingIndex}",
        arguments = listOf(navArgument("drawingIndex") { type = NavType.IntType })
    ) { backStackEntry ->
        val index = backStackEntry.arguments?.getInt("drawingIndex") ?: 0
        val drawing = cataloge[index]

        CanvasScreen(
            drawing = drawing,
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
```

**Destinations**:
- `dashboard` - Main screen (gallery)
- `canvas/{drawingIndex}` - Drawing canvas with argument

---

## Testing Strategy

### Unit Tests

**Location**: `module/src/test/`

**Coverage**:
- ViewModels with coroutine testing
- Repository logic
- Domain entities

**Example**: `feature/paintingcanvas/src/test/.../EditorViewModelTest.kt`

### Instrumented Tests

**Location**: `module/src/androidTest/`

**Coverage**:
- Compose UI tests
- Navigation tests
- Integration tests

**Tools**:
- JUnit, MockK for mocking
- Turbine for Flow testing
- Kotlinx Coroutines Test
- Compose UI Testing

### Code Coverage

**Command**: `./gradlew jacocoTestReport`

**Output**: `app/build/reports/jacoco/jacocoTestReport/html/index.html`

Configured to include:
- Unit test coverage
- Instrumented test coverage
- Coverage from all modules

---

## Key Technologies

| Category | Technology |
|----------|-----------|
| **UI** | Jetpack Compose, Material3 |
| **Architecture** | MVVM, Clean Architecture |
| **Navigation** | Compose Navigation (Single Activity) |
| **DI** | Koin |
| **Database** | Room (with Flow, suspend) |
| **Async** | Kotlin Coroutines, Flow |
| **Image Loading** | Glide |
| **Analytics** | Firebase Analytics, Crashlytics |
| **Animations** | Lottie |
| **Build** | Gradle Kotlin DSL, Convention Plugins |

---

## Development Guidelines

### Adding a New Feature Module

1. **Create module structure**:
   ```
   feature/
   └── myfeature/
       ├── build.gradle.kts
       ├── src/
       │   ├── main/
       │   │   ├── AndroidManifest.xml
       │   │   └── java/com/pdaa/crayon/myfeature/
       │   └── test/
       ```

2. **Configure build.gradle.kts**:
   ```kotlin
   plugins {
       id("pdaa.android.feature")
   }

   android {
       namespace = "com.pdaa.crayon.myfeature"
   }

   dependencies {
       implementation(project(":domain:mydomain"))
   }
   ```

3. **Add to settings.gradle.kts**:
   ```kotlin
   include(":feature:myfeature")
   ```

4. **Add to app dependencies**:
   ```kotlin
   implementation(project(":feature:myfeature"))
   ```

### Module Dependency Rules

```
✅ ALLOWED:
feature -> domain
feature -> feature:common
app -> feature
app -> domain

❌ FORBIDDEN:
domain -> feature
domain -> app
feature -> app
feature -> data (use domain interfaces instead)
```

### State Management Best Practices

**Use immutable data classes**:
```kotlin
// ✅ GOOD
data class DrawingListState(
    val data: List<DrawingUI> = listOf(),
    val error: String = "",
    val isLoading: Boolean = false
)

// ❌ BAD
data class DrawingListState(
    var data: List<DrawingUI> = listOf(),  // Mutable!
    var error: String = "",
    var isLoading: Boolean = false
)
```

**Update state with copy()**:
```kotlin
uiState.value = uiState.value.copy(
    data = newData,
    isLoading = false
)
```

---

## Important Notes

### Database Operations

- ✅ All DAO methods are `suspend` or return `Flow`
- ✅ NO `.allowMainThreadQueries()` - all operations are async
- ✅ Repository pattern with interfaces

### ViewModel Best Practices

- Use `viewModelScope` for coroutines
- Expose state as `StateFlow` or `State`
- Keep business logic in ViewModels, not in Composables
- Depend on interfaces (e.g., `PaintingDataSource`), not implementations

### Canvas System

The canvas uses:
- `EditorObject` - Represents drawing paths
- `EditorState` - Immutable state for the canvas
- `EditorEvent` - Events for user interactions
- `EditorTool` - Tool configurations (brush, eraser, etc.)

All canvas state updates use the `copy()` pattern for immutability.

---

## Common Pitfalls to Avoid

1. ❌ Don't use `var` in data classes - use `val` and `copy()`
2. ❌ Don't depend on concrete implementations - use interfaces
3. ❌ Don't put business logic in Composables - use ViewModels
4. ❌ Don't access Room database on main thread
5. ❌ Don't create circular module dependencies
6. ❌ Don't mix Spanish and English in code/comments

---

## Resources

- **Architecture Guide**: This follows Clean Architecture principles
- **Compose Guidelines**: Material3 design system
- **Koin Documentation**: https://insert-koin.io/
- **Room Documentation**: https://developer.android.com/training/data-storage/room

---

**Last Updated**: After migration to Single Activity Architecture and paintingcanvas module creation
