# Feature: Dashboard

Main entry point after launch. Hosts the bottom navigation, the in-tab
content for HOME / DRAWINGS / PAINTINGS, and the FAB used to enter the
canvas.

## Key Files

| Area | Files |
|------|-------|
| Screen / VM | `ui/Dashboard.kt`, `ui/DashboardViewModel.kt` |
| Bottom nav | `ui/bottomBarNavigation/DashboardBottomNavigation.kt` |
| Drawings tab | `ui/drawings/DrawingsCatalog.kt`, `DrawingCell.kt`, `DrawingCategoryHeader.kt`, `CategoryFilterChip.kt`, `ExpandableDrawingsCatalog.kt`, `DrawingsEmptyFilterState.kt`, `DrawingLoadingScreen.kt` |
| Paintings tab | `ui/paintings/PaintingsScreen.kt`, `PaintingSection.kt` |
| FAB | `ui/fab/FloatingActionButton.kt`, `ui/fab/ScrollAwareFAB.kt` |
| State | `ui/stateEntities/DrawingListState.kt`, `PaintingsListState.kt` |
| Categories | `ui/drawings/data/DrawingCategory.kt` |

## Bottom Navigation

`SCREENS` currently registers HOME (default), DRAWINGS, and PAINTINGS.
The `SETTINGS` value exists in `DestinationNames` but is **not yet wired**.

| Destination | Default? | Content |
|-------------|----------|---------|
| HOME | ✅ | Carousels (delegated to `:feature:home`) |
| DRAWINGS | | Templates catalog with filters and categories |
| PAINTINGS | | Completed paintings gallery |
| SETTINGS | not wired | Reserved for future use |

```kotlin
enum class DestinationNames { HOME, DRAWINGS, PAINTINGS, SETTINGS }
```

### State Management with rememberSaveable

**Critical**: Only save **serializable** types with `rememberSaveable`:

```kotlin
// ✅ CORRECT - Save enum (serializable)
var selectedScreenName by rememberSaveable { mutableStateOf(DestinationNames.HOME) }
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

The Dashboard exposes four navigation callbacks. Selection of a template is
**by drawing ID** — `MainActivity` is responsible for resolving the ID into
the index used by `canvas/{drawingIndex}`.

```kotlin
@Composable
fun Dashboard(
    modifier: Modifier = Modifier,
    onNavigateToDrawingDesk: () -> Unit,
    onNavigateToPaintingDetail: (String) -> Unit = {},
    onNavigateToBlankCanvas: () -> Unit = {},
    onNavigateToAdventure: () -> Unit = {},          // future phase
    selectedDrawingId: MutableState<String>,
    dashboardViewModel: DashboardViewModel,
)
```

## Architecture

```
Dashboard (Scaffold + ScrollAwareFAB)
├── BottomNavigation (HOME / DRAWINGS / PAINTINGS)
│   ├── Home Tab      → HomeScreen      (from :feature:home)
│   ├── Drawings Tab  → DrawingsCatalog / ExpandableDrawingsCatalog
│   └── Paintings Tab → PaintingsScreen (from :feature:paintings)
```

## Dependencies

**Project Modules**:
- `:feature:common` - Theme, AnalyticsManager
- `:feature:home` - HomeScreen for the HOME tab
- `:feature:paintings` - Paintings screen
- `:domain:drawing` - DrawingUI, DrawingLocalDataSource
- `:domain:painting` - PaintingUI

**External Libraries**:
- Jetpack Compose
- Compose Navigation
- Koin (DI)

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