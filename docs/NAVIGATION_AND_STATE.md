# Navigation and State Management

This document describes navigation architecture and state management patterns in Crayon.

## Navigation Architecture

Crayon uses **Single Activity Architecture** with **Jetpack Compose Navigation**.

**Implementation**: `app/src/main/java/com/pdaa/crayon/MainActivity.kt`

---

## Navigation Graph

### Routes

| Route | Parameters | Description |
|-------|------------|-------------|
| `dashboard` | — | Start: bottom nav (HOME / DRAWINGS / PAINTINGS) |
| `canvas/blank` | — | Drawing canvas with no template (free-draw) |
| `canvas/{drawingIndex}` | `drawingIndex: Int` | Drawing canvas for a template; if the template is remote and not yet downloaded, `DrawingLoadingScreen` is shown first |
| `painting/{paintingId}` | `paintingId: String` | Full-screen painting detail |

### Navigation Flow

```
Dashboard (Bottom Nav)
├─> Drawings Tab
│   └─> Select Drawing ──> Canvas Screen
├─> Paintings Tab
│   └─> Select Painting ──> Painting Detail Screen
└─> Settings Tab (Future)
```

---

## NavHost Implementation

The real implementation lives in `app/MainActivity.kt`. Sketch:

```kotlin
NavHost(navController, startDestination = "dashboard") {

    composable("dashboard") {
        // Selection is keyed by drawing ID (String), not by index — so the
        // dashboard can scroll/filter without breaking navigation.
        val selectedDrawingId = rememberSaveable { mutableStateOf("") }
        Dashboard(
            onNavigateToDrawingDesk = {
                val idx = dashboardViewModel.drawingList.value.data
                    .indexOfFirst { it.id == selectedDrawingId.value }
                if (idx != -1) navController.navigate("canvas/$idx")
            },
            onNavigateToPaintingDetail = { id -> navController.navigate("painting/$id") },
            onNavigateToBlankCanvas = { navController.navigate("canvas/blank") },
            onNavigateToAdventure = { /* future phase */ },
            selectedDrawingId = selectedDrawingId,
            dashboardViewModel = dashboardViewModel,
        )
    }

    composable("canvas/blank") {
        CanvasScreen(
            drawing = BlankDrawing.create(),
            onNavigateBack = { navController.popBackStack() },
        )
    }

    composable(
        route = "canvas/{drawingIndex}",
        arguments = listOf(navArgument("drawingIndex") {
            type = NavType.IntType; defaultValue = 0
        }),
    ) { entry ->
        // For a remote template, MainActivity inserts a `DrawingLoadingScreen`
        // between the dashboard and the canvas to handle the download flow.
        // Local templates go straight to CanvasScreen.
    }

    composable(
        route = "painting/{paintingId}",
        arguments = listOf(navArgument("paintingId") { type = NavType.StringType }),
    ) { entry ->
        PaintingDetailScreen(
            paintingId = entry.arguments?.getString("paintingId").orEmpty(),
            onNavigateBack = { navController.popBackStack() },
        )
    }
}
```

`MainActivity.onCreate` also drives the **first-launch notification permission
flow** via `NotificationPermissionManager` + `AnalyticsManager`.

---

## Navigation Patterns

### Forward Navigation

Use `navController.navigate(route)`:

```kotlin
// Navigate to canvas with drawing index
navController.navigate("canvas/5")

// Navigate to painting detail
navController.navigate("painting/${paintingId}")
```

### Back Navigation

Use `navController.popBackStack()`:

```kotlin
IconButton(onClick = { navController.popBackStack() }) {
    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
}
```

Or pass as callback:

```kotlin
CanvasScreen(
    drawing = drawing,
    onNavigateBack = { navController.popBackStack() }
)
```

---

## State Management

Crayon uses **MVVM pattern** with **StateFlow** for reactive state management.

### State Management Patterns

The app uses two main patterns for UI state:

#### 1. Loading/Error/Success Pattern (Sealed Classes)

Use when states are **mutually exclusive** (Loading OR Success OR Error):

```kotlin
// Paintings detail screen state
sealed class PaintingDetailState {
    data object Loading : PaintingDetailState()
    data class Success(val painting: PaintingUI) : PaintingDetailState()
    data class Error(val message: String) : PaintingDetailState()
}
```

**When to use**:
- Data is either loading, loaded, or failed
- No combinations needed (can't be loading AND showing data)

#### 2. Data/Loading/Error Pattern (Data Classes)

Use when you need **combinations** (data + loading, data + error):

```kotlin
// Drawings list state
data class DrawingListState(
    val data: List<DrawingUI> = listOf(),
    val error: String = "",
    val isLoading: Boolean = false
)
```

**When to use**:
- Need to show data while loading more (pagination)
- Can display old data with error message
- Multiple flags can be true simultaneously

---

## ViewModel Best Practices

### Use Immutable State

```kotlin
// ✅ GOOD - Immutable data class
data class DrawingListState(
    val data: List<DrawingUI> = listOf(),
    val error: String = "",
    val isLoading: Boolean = false
)

// ❌ BAD - Mutable properties
data class DrawingListState(
    var data: List<DrawingUI> = listOf(),  // Mutable!
    var error: String = "",
    var isLoading: Boolean = false
)
```

### Update State with copy()

```kotlin
uiState.value = uiState.value.copy(
    data = newData,
    isLoading = false
)
```

### Expose State as StateFlow

```kotlin
class DashboardViewModel : ViewModel() {
    private val _drawingList = MutableStateFlow(DrawingListState())
    val drawingList: StateFlow<DrawingListState> = _drawingList.asStateFlow()

    fun loadDrawings() {
        viewModelScope.launch {
            _drawingList.value = _drawingList.value.copy(isLoading = true)
            // Load data...
        }
    }
}
```

### Depend on Interfaces, Not Implementations

```kotlin
// ✅ GOOD - Depends on interface
class PaintingsViewModel(
    private val paintingDataSource: PaintingDataSource  // Interface
) : ViewModel()

// ❌ BAD - Depends on implementation
class PaintingsViewModel(
    private val repository: PaintingLocalRepository  // Concrete class
) : ViewModel()
```

---

## Composable State Management

### rememberSaveable for Configuration Changes

Use `rememberSaveable` to survive configuration changes (screen rotation):

```kotlin
// ✅ CORRECT - Save serializable enum
var selectedScreenName by rememberSaveable { mutableStateOf(DestinationNames.DRAWINGS) }
val selectedScreen = DashboardViewModel.SCREENS.first { it.name == selectedScreenName }

// ❌ WRONG - Cannot save complex object
var selectedScreen by rememberSaveable { mutableStateOf(DashboardViewModel.SCREENS.first()) }
```

**Rules**:
- Only use `rememberSaveable` with **primitive types** or **Parcelable/Serializable objects**
- For complex objects, save an ID/enum and reconstruct the object

### State Hoisting

Hoist state to the appropriate level:

```kotlin
// ✅ GOOD - State hoisted to parent
@Composable
fun Dashboard(selectedDrawingIndex: MutableIntState) {
    DrawingsCatalog(
        onDrawingSelected = { index -> selectedDrawingIndex.intValue = index }
    )
}

// ❌ BAD - State trapped in child
@Composable
fun DrawingsCatalog() {
    var selectedIndex by remember { mutableIntStateOf(0) }
    // Parent can't access selectedIndex
}
```

---

## Dashboard & Bottom Navigation

The Dashboard uses a bottom navigation bar to switch between views.

### Components

- `Dashboard.kt` - Main container with Scaffold and bottom navigation
- `DashboardBottomNavigation.kt` - Bottom navigation bar component
- `BottomNavigationBarItem` - Data class for navigation items
- `DestinationNames` - Enum defining destinations

### Destinations

| Destination | Default? | Content |
|-------------|----------|---------|
| HOME | ✅ default tab | Carousels (new + suggestions) |
| DRAWINGS | | Drawing templates catalog |
| PAINTINGS | | Completed paintings gallery |
| SETTINGS | | Defined in the enum, **not yet wired** in `SCREENS` |

**Implementation**: [feature/dashboard/README.md](../feature/dashboard/README.md)

---

## Canvas State Management

The canvas uses immutable state with the `copy()` pattern:

### Editor State

```kotlin
data class EditorState(
    val objects: List<EditorObject> = emptyList(),
    val selectedTool: EditorTool = EditorTool.Pencil,
    val selectedColor: Color = Color.Black,
    val strokeWidth: Float = 10f
)
```

### Editor Events

```kotlin
sealed class EditorEvent {
    data class ToolSelected(val tool: EditorTool) : EditorEvent()
    data class ColorSelected(val color: Color) : EditorEvent()
    data class StrokeWidthChanged(val width: Float) : EditorEvent()
    data object Undo : EditorEvent()
    data object Redo : EditorEvent()
}
```

**Implementation**: [feature/paintingcanvas/README.md](../feature/paintingcanvas/README.md)

---

## Future Improvements

### Deep Links

Consider adding deep links for direct navigation:

```kotlin
val uri = "crayon://painting/{paintingId}"
composable(
    route = "painting/{paintingId}",
    deepLinks = listOf(navDeepLink { uriPattern = uri })
) { /* ... */ }
```

### Navigation Transitions

Consider adding custom transitions for screen navigation:

```kotlin
composable(
    route = "canvas/{drawingIndex}",
    enterTransition = { slideInHorizontally() },
    exitTransition = { slideOutHorizontally() }
) { /* ... */ }
```

---

## See Also

- [ARCHITECTURE.md](ARCHITECTURE.md) - Architectural principles
- [app/README.md](../app/README.md) - NavHost implementation
- [feature/dashboard/README.md](../feature/dashboard/README.md) - Bottom navigation
- [feature/paintingcanvas/README.md](../feature/paintingcanvas/README.md) - Canvas state