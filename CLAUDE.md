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

### Target Audience

**Crayon is designed for children** who may not yet be able to read. The app prioritizes:
- **Visual feedback** over text-based messages
- **Intuitive interactions** that don't require reading instructions
- **Playful animations** that provide clear cause-and-effect feedback
- **Emoji-first communication** for universal understanding

All UX decisions should consider this audience and avoid relying on text comprehension.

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
- **JVM Target**: 21

---

## Versioning and Releases

The project follows **Semantic Versioning** for releases published to Google Play Store.

### Version Configuration

Version information is centralized in `gradle/libs.versions.toml`:

```toml
[versions]
# App versioning
projectApplicationId = "com.pdaa.crayon"
projectVersionCode = "9"        # Build number (increments with each release)
projectVersionName = "1.2"      # User-facing version (semantic versioning)
```

### Versioning Strategy

- **versionCode**: Integer that increments with each release (used by Play Store for updates)
- **versionName**: Semantic version string (MAJOR.MINOR) displayed to users
  - **MAJOR**: Incremented for significant changes or complete redesigns (1.x → 2.x)
  - **MINOR**: Incremented for new features or notable improvements (1.1 → 1.2)

### Creating Release Tags

When publishing a new version to the Google Play Store, create an annotated Git tag using the **versionName** with `v` prefix:

```bash
# 1. Update version in gradle/libs.versions.toml
# Update projectVersionCode and projectVersionName

# 2. Commit the version bump
git add gradle/libs.versions.toml
git commit -m "Release: Bump version to 1.2 (build 9)"

# 3. Create annotated tag with versionName
git tag -a v1.2 -m "Release version 1.2 (build 9)

Published to Google Play Store on December 15, 2025.
"

# 4. Push commits and tags to remote
git push origin main
git push origin v1.2
```

### Tag Naming Convention

- **Format**: `v{MAJOR}.{MINOR}` (matches versionName)
- **Examples**: `v1.0`, `v1.1`, `v1.2`, `v2.0`
- **NOT**: `v9` (versionCode), `release/1.2`, `1.2` (without v prefix)

### Release Checklist

Before creating a release tag:

1. ✅ Update `projectVersionCode` (increment by 1)
2. ✅ Update `projectVersionName` (follow semantic versioning)
3. ✅ Run full test suite: `./gradlew test connectedAndroidTest`
4. ✅ Generate coverage report: `./gradlew jacocoTestReport`
5. ✅ Build release APK: `./gradlew assembleRelease`
6. ✅ Test release build on multiple devices
7. ✅ Commit version changes with clear message
8. ✅ Create annotated tag with release notes
9. ✅ Push commits and tags to repository
10. ✅ Upload to Google Play Console

### Viewing Release History

```bash
# List all release tags
git tag -l "v*"

# Show tag details
git show v1.2

# List tags with messages
git tag -l -n9 "v*"
```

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
│   ├── dashboard/                    # Dashboard feature with bottom navigation
│   │   ├── ui/
│   │   │   ├── Dashboard.kt          # Main dashboard with Scaffold
│   │   │   ├── DashboardViewModel.kt # Dashboard state management
│   │   │   ├── bottomBarNavigation/  # Bottom navigation components
│   │   │   │   └── DashboardBottomNavigation.kt
│   │   │   ├── drawings/             # Drawings catalog view
│   │   │   │   └── DrawingsCatalog.kt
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
│   ├── paintings/                    # Paintings gallery feature
│   │   ├── PaintingsScreen.kt        # Main paintings list screen
│   │   ├── PaintingsViewModel.kt     # Paintings state management
│   │   ├── PaintingCard.kt           # Individual painting card component
│   │   ├── CategoryHeader.kt         # Expandable category headers
│   │   └── build.gradle.kts          # Uses: pdaa.android.feature
│   │
│   ├── paintingdetail/               # Painting detail view feature
│   │   ├── PaintingDetailScreen.kt   # Full-screen painting view
│   │   ├── PaintingDetailViewModel.kt # Detail state management
│   │   └── build.gradle.kts          # Uses: pdaa.android.feature
│   │
│   └── common/                       # Shared UI components
│       ├── theme/
│       ├── components/
│       └── utils/                    # Shared utilities
│           └── AspectRatioConstants.kt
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
- `:feature:dashboard` - Main dashboard with bottom navigation, displays drawings and paintings
- `:feature:paintingcanvas` - Drawing canvas for creating and editing artwork
- `:feature:paintings` - Gallery view of completed paintings organized by categories
- `:feature:paintingdetail` - Full-screen detail view of individual paintings
- `:feature:common` - Shared UI components, theme, and utilities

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

// feature/paintingdetail/PaintingDetailScreen.kt
@Composable
fun PaintingDetailScreen(
    paintingId: String,
    onNavigateBack: () -> Unit,
    viewModel: PaintingDetailViewModel = koinViewModel { parametersOf(paintingId) }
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
    // Main dashboard with bottom navigation
    composable("dashboard") {
        val selectedDrawingIndex = rememberSaveable { mutableIntStateOf(0) }

        Dashboard(
            onNavigateToDrawingDesk = {
                navController.navigate("canvas/${selectedDrawingIndex.intValue}")
            },
            onNavigateToPaintingDetail = { paintingId ->
                navController.navigate("painting/$paintingId")
            },
            selectedDrawingIndex = selectedDrawingIndex,
            dashboardViewModel = dashboardViewModel
        )
    }

    // Drawing canvas screen
    composable(
        route = "canvas/{drawingIndex}",
        arguments = listOf(navArgument("drawingIndex") {
            type = NavType.IntType
            defaultValue = 0
        })
    ) { backStackEntry ->
        val drawingIndex = backStackEntry.arguments?.getInt("drawingIndex") ?: 0
        val drawings = dashboardViewModel.drawingList.collectAsState().value.data
        val drawing = drawings.getOrNull(drawingIndex)

        drawing?.let {
            CanvasScreen(
                drawing = it.asDrawing(),
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }

    // Painting detail screen
    composable(
        route = "painting/{paintingId}",
        arguments = listOf(navArgument("paintingId") {
            type = NavType.StringType
        })
    ) { backStackEntry ->
        val paintingId = backStackEntry.arguments?.getString("paintingId") ?: ""

        PaintingDetailScreen(
            paintingId = paintingId,
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
```

**Navigation Graph**:
- `dashboard` - Main screen with bottom navigation (Drawings/Paintings tabs)
- `canvas/{drawingIndex}` - Drawing canvas for creating artwork (Int parameter)
- `painting/{paintingId}` - Full-screen view of a completed painting (String parameter)

**Navigation Pattern**:
- Dashboard → Canvas (to create/edit drawings)
- Dashboard → Painting Detail (to view completed paintings)
- Both Canvas and Painting Detail can navigate back to Dashboard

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

### Animation Testing

**Manual Testing Checklist:**
- [ ] Lottie animation displays correctly on save success
- [ ] Lottie auto-dismisses after 2.5 seconds
- [ ] Save button shows all animation states (scale, rotation, color, icon change)
- [ ] Error overlay displays with emoji and auto-dismisses after 3 seconds
- [ ] Cannot tap save button multiple times during save (button disabled)
- [ ] Animations perform smoothly on API 24 (minSdk) devices
- [ ] No memory leaks from Lottie animations

---

## Material 3 Expressive Design System

**Crayon utiliza Material 3 Expressive**, un sistema de diseño expresivo y dinámico de Google respaldado por extensa investigación de UX (46 estudios, 18,000+ participantes). Este sistema está optimizado para crear experiencias vibrantes, emotivas y delightful - perfectamente alineado con nuestra audiencia infantil.

### ¿Qué es Material 3 Expressive?

Material 3 Expressive es una expansión de Material Design 3 presentada en mayo de 2025, que incluye:

- **Deeper tonal palettes**: Paletas de color más profundas y ricas
- **Variable fonts**: Tipografía dinámica con ejes ajustables (peso/ancho)
- **Expressive shapes**: Formas distintivas más orgánicas y redondeadas
- **Enhanced motion**: Sistema de física con animaciones spring expresivas
- **Updated components**: Componentes con mayor personalidad visual

**Referencias oficiales:**
- [Material 3 Styles Overview](https://m3.material.io/styles)
- [Compose Material3 Releases](https://developer.android.com/jetpack/androidx/releases/compose-material3)
- [Material 3 Expressive Research](https://supercharge.design/blog/material-3-expressive)

### Implementación en Crayon

#### Theme Provider

**Ubicación**: `feature/common/src/main/java/com/pdaa/crayon/common/theme/Theme.kt`

```kotlin
@Composable
fun CrayonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = colorScheme,  // Light/Dark/Dynamic
        typography = Typography,     // Complete M3 Expressive scale
        shapes = Shapes,             // Centralized organic shapes
        content = content
    )
}
```

**Características:**
- Soporte para dynamic color (Material You en Android 12+)
- Esquemas light/dark completos
- Edge-to-edge con window insets
- Material3 1.5.0-alpha10 (latest con componentes Expressive)

---

#### Typography System

**Ubicación**: `feature/common/src/main/java/com/pdaa/crayon/common/theme/Type.kt`

Crayon implementa la **escala tipográfica completa** de Material 3 Expressive con 13 estilos:

| Categoría | Estilos | Tamaños | Uso |
|-----------|---------|---------|-----|
| **Display** | Large, Medium, Small | 57sp, 45sp, 36sp | Titulares grandes y expresivos |
| **Headline** | Large, Medium, Small | 32sp, 28sp, 24sp | Encabezados de secciones |
| **Title** | Large, Medium, Small | 22sp, 16sp, 14sp | Títulos de componentes |
| **Body** | Large, Medium, Small | 16sp, 14sp, 12sp | Texto de contenido |
| **Label** | Large, Medium, Small | 14sp, 12sp, 11sp | Etiquetas UI |

**Uso:**
```kotlin
Text(
    text = "¡Bienvenido!",
    style = MaterialTheme.typography.headlineLarge
)

Text(
    text = "Descripción del dibujo",
    style = MaterialTheme.typography.bodyMedium
)
```

**Nota:** Todas las tipografías usan `FontFamily.Default`. En el futuro se puede considerar una fuente rounded (ej: Nunito, Quicksand) más amigable para niños.

---

#### Shape System

**Ubicación**: `feature/common/src/main/java/com/pdaa/crayon/common/theme/Shape.kt`

Sistema centralizado de formas expresivas y redondeadas:

**Material3 Shapes estándar:**
```kotlin
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),   // Elementos muy pequeños
    small = RoundedCornerShape(8.dp),        // Chips, badges
    medium = RoundedCornerShape(12.dp),      // Cards, buttons
    large = RoundedCornerShape(16.dp),       // Modals, sheets
    extraLarge = RoundedCornerShape(28.dp)   // Dialogs, heroes
)
```

**Shapes específicas de Crayon:**
```kotlin
object CrayonShapes {
    // Canvas y elementos de dibujo
    val canvasContainer = RoundedCornerShape(16.dp)
    val toolButton = RoundedCornerShape(12.dp)
    val colorPicker = RoundedCornerShape(24.dp)

    // Gallery y paintings
    val paintingCard = RoundedCornerShape(20.dp)
    val categoryHeader = RoundedCornerShape(16.dp)

    // Feedback overlays
    val successOverlay = RoundedCornerShape(24.dp)
    val errorMessage = RoundedCornerShape(16.dp)

    // Bottom sheets
    val bottomSheet = RoundedCornerShape(
        topStart = 28.dp, topEnd = 28.dp,
        bottomStart = 0.dp, bottomEnd = 0.dp
    )
}
```

**Uso:**
```kotlin
// Shapes estándar de Material3
Surface(shape = MaterialTheme.shapes.medium) { /* ... */ }

// Shapes específicas de Crayon
Surface(shape = CrayonShapes.paintingCard) { /* ... */ }
```

---

#### Color System

**Ubicación**: `feature/common/src/main/java/com/pdaa/crayon/common/theme/Color.kt`

**Esquema de colores** sigue Material 3 con soporte para:
- ✅ Light theme (primarios azules, secundarios dorados)
- ✅ Dark theme (primarios azul claro, secundarios amarillo)
- ✅ Dynamic color (Material You en Android 12+)

**Tokens principales:**
- `primary` / `onPrimary`: Acciones principales, selección
- `secondary` / `onSecondary`: Acciones secundarias, controles
- `tertiary` / `onTertiary`: Acentos, elementos destacados
- `error` / `onError`: Mensajes de error
- `surface` / `onSurface`: Fondos de contenedores
- `surfaceVariant`: Contenedores sutiles
- `background`: Fondo de pantalla

**Uso:**
```kotlin
Box(
    modifier = Modifier
        .background(MaterialTheme.colorScheme.primary)
)

Text(
    text = "Error",
    color = MaterialTheme.colorScheme.onErrorContainer
)
```

**Paletas de dibujo** (`ColorPalette.kt`):
- BASIC (18 colores): Colores primarios
- PASTELS (20 colores): Tonos suaves
- EARTH_TONES (18 colores): Marrones y verdes naturales
- BRIGHT (20 colores): Colores saturados y vivos
- GRAYSCALE (15 colores): Espectro completo de grises

---

### Best Practices para Material 3 Expressive

#### 1. Usar Typography Semántica

```kotlin
// ❌ EVITAR - Tamaño fijo hardcoded
Text(text = "Título", fontSize = 24.sp)

// ✅ CORRECTO - Escala semántica del tema
Text(text = "Título", style = MaterialTheme.typography.headlineSmall)
```

**Por qué:** Las escalas semánticas se ajustan automáticamente si cambias el tema, mantienen consistencia visual, y facilitan accesibilidad.

---

#### 2. Usar Shapes Centralizadas

```kotlin
// ❌ EVITAR - Shape inline repetida
Surface(shape = RoundedCornerShape(12.dp)) { /* ... */ }

// ✅ CORRECTO - Shape del sistema
Surface(shape = MaterialTheme.shapes.medium) { /* ... */ }

// ✅ CORRECTO - Shape específica de Crayon
Surface(shape = CrayonShapes.canvasContainer) { /* ... */ }
```

**Por qué:** Centralización permite cambiar todos los radios de una vez, mantiene consistencia visual, y facilita adopción de nuevos estilos de M3 Expressive.

---

#### 3. Acceder Colores del Tema

```kotlin
// ❌ EVITAR - Color hardcoded
Box(modifier = Modifier.background(Color.Blue))

// ✅ CORRECTO - Color del tema
Box(modifier = Modifier.background(MaterialTheme.colorScheme.primary))
```

**Por qué:** Los colores del tema se adaptan a light/dark mode y dynamic color automáticamente, manteniendo contraste apropiado.

---

#### 4. Animaciones Expresivas

Material 3 Expressive enfatiza animaciones **spring** para feedback playful:

```kotlin
// ✅ BUENO - Spring animation para feedback visual
val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.9f else 1f,
    animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
)

// Ejemplo en SavePaintButton
animate(
    targetValue = targetSize,
    animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy
    )
)
```

**Principios de motion expresivo:**
- Usar spring physics en lugar de tween para naturalidad
- DampingRatioMediumBouncy para feedback juguetón
- Duraciones cortas (300-600ms) para respuesta inmediata
- Auto-dismissal en feedback overlays (2-3 segundos)

---

### Dependencies

**Versión de Material3** (`gradle/libs.versions.toml`):
```toml
material3 = "1.5.0-alpha10"  # Soporta componentes M3 Expressive
```

**Nota:** Material 3 Expressive está en fase **alpha**. Las APIs están estabilizándose. Se recomienda actualizar a versiones beta/stable cuando estén disponibles.

**Instalación:**
```kotlin
dependencies {
    implementation("androidx.compose.material3:material3:1.5.0-alpha10")
}
```

---

## Key Technologies

| Category | Technology |
|----------|-----------|
| **UI** | Jetpack Compose, Material 3 Expressive |
| **Architecture** | MVVM, Clean Architecture |
| **Navigation** | Compose Navigation (Single Activity) |
| **DI** | Koin |
| **Database** | Room (with Flow, suspend) |
| **Async** | Kotlin Coroutines, Flow |
| **Image Loading** | Coil (AsyncImage for paintings), Glide |
| **Analytics** | Firebase Analytics, Crashlytics |
| **Animations** | Lottie |
| **Build** | Gradle Kotlin DSL, Convention Plugins |
| **State Persistence** | rememberSaveable (with serializable types only) |

---

## Visual Feedback Patterns for Kids

### Success Feedback Pattern

When an action succeeds (e.g., saving a drawing), use:

1. **Lottie Animation Overlay**
   - Full-screen semi-transparent overlay (30% black background)
   - Centered celebration animation (300dp)
   - Auto-dismisses after 2.5 seconds
   - Blocks interaction during animation

2. **Button Animation**
   - Scale spring animation (MediumBouncy)
   - Color transition: Gray → Action color → Success green
   - Icon change on success (e.g., Save → Check)
   - 360° rotation on success

**Example:** SavePaintButton in `feature/paintingcanvas`

### Error Feedback Pattern

When an error occurs:

1. **Emoji-First Message**
   - Large emoji (32sp or 24sp): 😢, 😕, or context-appropriate
   - Minimal text: "Oops!" or similar single word
   - Bright error container color
   - Top-center position (doesn't cover action buttons)
   - Auto-dismisses after 3 seconds

**Example:** Save error in DrawingDesk

### Button State Patterns

Interactive buttons should show clear visual states:
- **Default:** Gray, standard size
- **Active/Pressed:** Slightly smaller (0.9x scale)
- **Processing:** Orange/amber color, pulsing or rotating
- **Success:** Green, larger (1.3x scale), checkmark icon
- **Disabled:** Reduced opacity, no interaction

### Animation Guidelines

- **Duration:** 2-3 seconds max for overlays, 300-600ms for button states
- **Easing:** Spring animations for playful feel (MediumBouncy damping)
- **Iteration:** Lottie animations play once, no loops
- **Auto-dismiss:** All feedback auto-dismisses, no manual close buttons
- **Interaction blocking:** Full-screen overlays prevent accidental taps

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

### UI State Patterns

The app uses sealed classes and data classes for representing different UI states:

**Loading/Error/Success Pattern**:
```kotlin
// Paintings detail screen state
sealed class PaintingDetailState {
    data object Loading : PaintingDetailState()
    data class Success(val painting: PaintingUI) : PaintingDetailState()
    data class Error(val message: String) : PaintingDetailState()
}
```

**Data/Loading/Error Pattern**:
```kotlin
// Drawings list state
data class DrawingListState(
    val data: List<DrawingUI> = listOf(),
    val error: String = "",
    val isLoading: Boolean = false
)
```

**When to use each**:
- Use **sealed classes** when states are mutually exclusive (Loading OR Success OR Error)
- Use **data classes with flags** when you need combinations (data + loading, data + error)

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

### Dashboard and Bottom Navigation

The Dashboard uses a bottom navigation bar to switch between different views:

**Components**:
- `Dashboard.kt` - Main container with Scaffold and bottom navigation
- `DashboardBottomNavigation.kt` - Bottom navigation bar component
- `BottomNavigationBarItem` - Data class for navigation items
- `DestinationNames` - Enum defining destinations (DRAWINGS, PAINTINGS, SETTINGS)

**State Management**:
```kotlin
// ✅ CORRECT - Save only serializable enum
var selectedScreenName by rememberSaveable { mutableStateOf(DestinationNames.DRAWINGS) }
val selectedScreen = DashboardViewModel.SCREENS.first { it.name == selectedScreenName }

// ❌ WRONG - Cannot save complex object with rememberSaveable
var selectedScreen by rememberSaveable { mutableStateOf(DashboardViewModel.SCREENS.first()) }
```

**Navigation Items**:
- DRAWINGS - Shows the drawing templates catalog
- PAINTINGS - Shows the completed paintings gallery
- SETTINGS - (Future) App settings

### Canvas System

The canvas uses:
- `EditorObject` - Represents drawing paths
- `EditorState` - Immutable state for the canvas
- `EditorEvent` - Events for user interactions
- `EditorTool` - Tool configurations (brush, eraser, etc.)

All canvas state updates use the `copy()` pattern for immutability.

### Paintings Gallery System

The paintings gallery displays completed artwork:
- `PaintingsScreen.kt` - Main screen with paintings organized by categories
- `PaintingCard.kt` - Individual painting card with image and metadata
- `CategoryHeader.kt` - Expandable/collapsible category headers
- `PaintingsViewModel` - Manages paintings state from database
- `AspectRatioConstants` - Defines consistent painting dimensions

**Features**:
- Categorized view of paintings (by drawing type)
- Expandable categories with smooth animations
- Tap to view full-screen detail
- Images loaded with Coil AsyncImage

### MagnifierView and Remote SVG Handling

**Location**: `feature/paintingcanvas/src/main/java/com/pdaa/crayon/paintingcanvas/magnifier/MagnifierView.kt`

The MagnifierView displays a 2x zoomed view of the drawing canvas, showing both user strokes and SVG templates (local or remote).

**Critical Implementation Detail - AsyncImagePainter with SVGs**:

When using `rememberAsyncImagePainter` to load SVG files, you **MUST** specify an explicit size in the `ImageRequest`, otherwise Coil cannot determine what dimensions to use for decoding the vector graphic and the painter will remain stuck in `Loading` state indefinitely.

```kotlin
// ❌ BAD - AsyncImagePainter will never finish loading
val painter = rememberAsyncImagePainter(
    model = ImageRequest.Builder(context)
        .data(File(svgPath))
        .decoderFactory(SvgDecoder.Factory())
        .build()
)

// ✅ GOOD - Explicit size allows SVG decoding
val painter = rememberAsyncImagePainter(
    model = ImageRequest.Builder(context)
        .data(File(svgPath))
        .decoderFactory(SvgDecoder.Factory())
        .size(
            width = canvasBounds.width.toInt(),
            height = canvasBounds.height.toInt()
        )
        .build()
)
```

**Why this happens**:
- SVGs are vector graphics with no inherent pixel dimensions
- Coil needs to know what size to rasterize the SVG to
- `AsyncImage` composable handles this automatically via its size constraints
- `rememberAsyncImagePainter` requires manual size specification

**Additional considerations**:
- Use `androidx.compose.runtime.key()` to force Canvas recomposition when async images load
- Handle `Size.Unspecified` and NaN values with `.takeIf { it.isFinite() && it > 0f }`
- Each rendering layer (user strokes, SVG, brush indicator) should use independent `save()`/`restore()` pairs to avoid transformation accumulation

**Reference**: Fixed in commit addressing MagnifierView SVG rendering for remote drawings.

---

## Code Quality Guidelines

### Dependency and Import Management

**IMPORTANT**: Always verify and clean up unused dependencies and imports in every file.

**Before committing code**:
1. ✅ Remove all unused imports from Kotlin files
2. ✅ Verify that all imported classes are actually used in the file
3. ✅ Check that module dependencies in `build.gradle.kts` are necessary
4. ✅ Use IDE's "Optimize Imports" feature regularly
5. ✅ Remove commented-out imports

**Examples**:
```kotlin
// ❌ BAD - Unused imports
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.Flow

@Composable
fun MyScreen() {
    Text("Hello") // Only Text is used
}

// ✅ GOOD - Only necessary imports
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun MyScreen() {
    Text("Hello")
}
```

**Module Dependencies**:
- Only add dependencies that are actively used in the module
- If removing code, check if any dependencies can be removed
- Prefer `implementation` over `api` unless exposing transitive dependencies

### Fully Qualified Names vs Imports

**IMPORTANT**: Always use `import` statements instead of fully qualified package names.

**Examples**:
```kotlin
// ❌ BAD - Using fully qualified names
fun logMessage() {
    android.util.Log.d("Tag", "Message")
}

val size = androidx.compose.ui.geometry.Size(100f, 100f)

// ✅ GOOD - Using imports
import android.util.Log
import androidx.compose.ui.geometry.Size

fun logMessage() {
    Log.d("Tag", "Message")
}

val size = Size(100f, 100f)
```

**Why?**
- Improves code readability
- Reduces visual clutter
- Makes refactoring easier
- Follows Kotlin/Android conventions

### Logging Best Practices

**Use Timber for logging** instead of Android's built-in `Log` class:

```kotlin
// ❌ BAD - Using android.util.Log
import android.util.Log

Log.d("MyTag", "Debug message")
Log.e("MyTag", "Error message", exception)

// ✅ GOOD - Using Timber
import timber.log.Timber

Timber.d("Debug message")
Timber.e(exception, "Error message")
```

**Timber advantages**:
- Automatic tagging based on calling class
- No-op in release builds (when not planted)
- Easier to add custom logging behavior
- Prevents crashes from null messages
- Better integration with crash reporting tools

**Note**: Timber must be initialized in the Application class:
```kotlin
class CrayonApp : Application() {
    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
```

---

## Common Pitfalls to Avoid

1. ❌ Don't use `var` in data classes - use `val` and `copy()`
2. ❌ Don't depend on concrete implementations - use interfaces
3. ❌ Don't put business logic in Composables - use ViewModels
4. ❌ Don't access Room database on main thread
5. ❌ Don't create circular module dependencies
6. ❌ Don't mix Spanish and English in code/comments
7. ❌ Don't leave unused imports in files - clean them up
8. ❌ Don't use `rememberSaveable` with non-serializable objects - use primitive types or enums

---

## Resources

- **Architecture Guide**: This follows Clean Architecture principles
- **Compose Guidelines**: Material3 design system
- **Koin Documentation**: https://insert-koin.io/
- **Room Documentation**: https://developer.android.com/training/data-storage/room

---

**Last Updated**: December 2025 - Added versioning and release management guidelines with semantic versioning standard (v1.2)
