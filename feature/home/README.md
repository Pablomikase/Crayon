# Feature: Home

This module provides the home screen with carousels of drawings.

## Purpose

Displays:
- New drawings carousel
- Suggested drawings carousel
- Quick access to popular drawings
- Navigation to canvas

## Key Files

| File | Purpose |
|------|---------|
| `HomeScreen.kt` | Main home screen |
| `HomeViewModel.kt` | State management for home content |

## Features

### New Drawings Carousel

Shows recently added drawings to the catalog.

### Suggestions Carousel

Shows personalized or popular drawing suggestions.

## State Management

```kotlin
data class HomeState(
    val newDrawings: List<DrawingUI> = emptyList(),
    val suggestedDrawings: List<DrawingUI> = emptyList(),
    val isLoading: Boolean = false,
    val error: String = ""
)
```

## Navigation

**Context**: Tab or screen in main navigation

**Navigate to canvas**:
```kotlin
HomeScreen(
    onDrawingSelected = { drawingIndex ->
        navController.navigate("canvas/$drawingIndex")
    }
)
```

## Analytics

Tracks drawing selection with context:

```kotlin
analytics.logEvent("drawing_selected") {
    param("drawing_name", drawing.name)
    param("drawing_id", drawing.id)
    param("screen_context", "home_new_drawings")  // or "home_suggestions"
}
```

## Dependencies

**Project Modules**:
- `:feature:common` - Theme, analytics
- `:domain:drawing` - DrawingUI, DrawingLocalDataSource

**External Libraries**:
- Jetpack Compose
- Koin (DI)

## See Also

- [/docs/NAVIGATION_AND_STATE.md](../../docs/NAVIGATION_AND_STATE.md) - State management
- [/docs/DEVELOPMENT_GUIDE.md](../../docs/DEVELOPMENT_GUIDE.md) - Analytics events
- [domain/drawing/README.md](../../domain/drawing/README.md) - Drawing entities