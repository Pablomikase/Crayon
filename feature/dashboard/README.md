# Feature: Dashboard

This module provides the main dashboard with bottom navigation.

## Purpose

Main entry point after app launch:
- Bottom navigation bar (Drawings, Paintings, Settings tabs)
- Scaffold structure for feature screens
- State coordination between tabs
- Navigation to canvas and painting detail

## Key Files

| File | Purpose |
|------|---------|
| `ui/Dashboard.kt` | Main dashboard with Scaffold |
| `ui/DashboardViewModel.kt` | Drawing list state management |
| `ui/bottomBarNavigation/DashboardBottomNavigation.kt` | Bottom navigation component |
| `ui/drawings/DrawingsCatalog.kt` | Drawings tab content |
| `ui/stateEntities/DrawingListState.kt` | UI state models |

## Bottom Navigation

### Destinations

| Destination | Icon | Content |
|-------------|------|---------|
| DRAWINGS | ✏️ | Drawing templates catalog |
| PAINTINGS | 🎨 | Completed paintings gallery |
| SETTINGS | ⚙️ | (Future) App settings |

**Enum**:
```kotlin
enum class DestinationNames {
    DRAWINGS,
    PAINTINGS,
    SETTINGS
}
```

### State Management with rememberSaveable

**Critical**: Only save **serializable** types with `rememberSaveable`:

```kotlin
// ✅ CORRECT - Save enum (serializable)
var selectedScreenName by rememberSaveable { mutableStateOf(DestinationNames.DRAWINGS) }
val selectedScreen = DashboardViewModel.SCREENS.first { it.name == selectedScreenName }

// ❌ WRONG - Cannot save complex object
var selectedScreen by rememberSaveable { mutableStateOf(DashboardViewModel.SCREENS.first()) }
```

**Why?**
- `rememberSaveable` survives configuration changes (rotation)
- Only primitive types and Parcelable/Serializable objects can be saved
- Enums are serializable by default

## Drawings Tab

**Component**: `ui/drawings/DrawingsCatalog.kt`

Displays:
- Grid/list of drawing templates
- Drawing selection
- Navigation to canvas

**State**:
```kotlin
data class DrawingListState(
    val data: List<DrawingUI> = listOf(),
    val error: String = "",
    val isLoading: Boolean = false
)
```

## Navigation

**Route**: `dashboard` (start destination)

**Navigate to Canvas**:
```kotlin
Dashboard(
    onNavigateToDrawingDesk = {
        navController.navigate("canvas/${selectedDrawingIndex.intValue}")
    }
)
```

**Navigate to Painting Detail**:
```kotlin
Dashboard(
    onNavigateToPaintingDetail = { paintingId ->
        navController.navigate("painting/$paintingId")
    }
)
```

## Architecture

```
Dashboard (Scaffold)
├── TopBar (if needed)
├── BottomNavigation
│   ├── Drawings Tab → DrawingsCatalog
│   ├── Paintings Tab → PaintingsScreen (from :feature:paintings)
│   └── Settings Tab → (Future)
```

## Dependencies

**Project Modules**:
- `:feature:common` - Theme
- `:feature:paintings` - Paintings screen
- `:domain:drawing` - DrawingUI, DrawingLocalDataSource
- `:domain:painting` - PaintingUI

**External Libraries**:
- Jetpack Compose
- Compose Navigation
- Koin (DI)

## Usage Example

```kotlin
@Composable
fun Dashboard(
    onNavigateToDrawingDesk: () -> Unit,
    onNavigateToPaintingDetail: (String) -> Unit,
    selectedDrawingIndex: MutableIntState,
    dashboardViewModel: DashboardViewModel = koinViewModel()
) {
    var selectedScreenName by rememberSaveable {
        mutableStateOf(DestinationNames.DRAWINGS)
    }

    Scaffold(
        bottomBar = {
            DashboardBottomNavigation(
                selected = selectedScreenName,
                onSelected = { selectedScreenName = it }
            )
        }
    ) { paddingValues ->
        when (selectedScreenName) {
            DestinationNames.DRAWINGS -> DrawingsCatalog(...)
            DestinationNames.PAINTINGS -> PaintingsScreen(...)
            DestinationNames.SETTINGS -> SettingsPlaceholder()
        }
    }
}
```

## Testing

```kotlin
@Test
fun `dashboard displays bottom navigation`() {
    composeTestRule.setContent {
        CrayonTheme {
            Dashboard(
                onNavigateToDrawingDesk = {},
                onNavigateToPaintingDetail = {},
                selectedDrawingIndex = mutableIntStateOf(0),
                dashboardViewModel = mockViewModel
            )
        }
    }

    composeTestRule.onNodeWithText("Drawings").assertIsDisplayed()
    composeTestRule.onNodeWithText("Paintings").assertIsDisplayed()
}
```

## See Also

- [/docs/NAVIGATION_AND_STATE.md](../../docs/NAVIGATION_AND_STATE.md) - Navigation and state
- [/docs/UI_DESIGN_SYSTEM.md](../../docs/UI_DESIGN_SYSTEM.md) - Bottom navigation design
- [feature/paintings/README.md](../paintings/README.md) - Paintings tab
- [app/README.md](../../app/README.md) - NavHost integration