# Feature: Paintings Gallery

This module displays the gallery of completed paintings organized by categories.

## Purpose

Provides:
- Gallery view of all completed paintings
- Paintings organized by drawing type (categories)
- Expandable/collapsible category headers
- Tap to view full-screen painting detail

## Key Files

| File | Purpose |
|------|---------|
| `PaintingsScreen.kt` | Main gallery screen |
| `PaintingsViewModel.kt` | State management, loads from database |
| `PaintingCard.kt` | Individual painting card component |
| `CategoryHeader.kt` | Expandable category header |

## State Management

Uses **data class with flags**:

```kotlin
data class PaintingsState(
    val paintings: Map<String, List<PaintingUI>> = emptyMap(),  // Grouped by category
    val expandedCategories: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val error: String = ""
)
```

**Why data class?**
- Can show data while loading more
- Can display data with error message
- Multiple flags can be true simultaneously

## Features

### Categorized View

Paintings are grouped by `drawingType`:

```kotlin
val paintingsByCategory = paintings.groupBy { it.drawingType }
```

Example categories:
- "Animals" - Cat, Dog, Horse drawings
- "Nature" - Tree, Flower, Sun drawings
- "Objects" - Car, House, Ball drawings

### Expandable Categories

**Component**: `CategoryHeader.kt`

```kotlin
@Composable
fun CategoryHeader(
    category: String,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .clickable { onToggle() }
            .animateContentSize()  // Smooth expansion
    ) {
        Text(category)
        Icon(
            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore
        )
    }
}
```

### Painting Cards

**Component**: `PaintingCard.kt`

Displays:
- Thumbnail image (loaded with Coil AsyncImage)
- Creation date
- Tap to navigate to detail view

## Image Loading

Uses **Coil AsyncImage** for thumbnails:

```kotlin
AsyncImage(
    model = painting.thumbnailPath ?: painting.imagePath,
    contentDescription = painting.drawingType,
    modifier = Modifier
        .aspectRatio(AspectRatioConstants.PAINTING_CARD),
    contentScale = ContentScale.Crop
)
```

## Navigation

**Destination**: Tab in Dashboard bottom navigation

**Navigate to detail**:
```kotlin
PaintingCard(
    painting = painting,
    onClick = { onNavigateToPaintingDetail(painting.id) }
)
```

## Dependencies

**Project Modules**:
- `:feature:common` - Theme, AspectRatioConstants
- `:domain:painting` - PaintingUI, PaintingDataSource

**External Libraries**:
- Jetpack Compose
- Coil (image loading)
- Koin (DI)

## Usage Example

```kotlin
@Composable
fun PaintingsScreen(
    onNavigateToPaintingDetail: (String) -> Unit,
    viewModel: PaintingsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LazyColumn {
        state.paintings.forEach { (category, paintings) ->
            item {
                CategoryHeader(
                    category = category,
                    isExpanded = category in state.expandedCategories,
                    onToggle = { viewModel.toggleCategory(category) }
                )
            }

            if (category in state.expandedCategories) {
                items(paintings) { painting ->
                    PaintingCard(
                        painting = painting,
                        onClick = { onNavigateToPaintingDetail(painting.id) }
                    )
                }
            }
        }
    }
}
```

## Testing

```kotlin
@Test
fun `toggle category expands and collapses`() = runTest {
    // Arrange
    val viewModel = PaintingsViewModel(mockDataSource)

    // Act
    viewModel.toggleCategory("Animals")

    // Assert
    assertTrue("Animals" in viewModel.state.value.expandedCategories)

    // Act again
    viewModel.toggleCategory("Animals")

    // Assert
    assertFalse("Animals" in viewModel.state.value.expandedCategories)
}
```

## See Also

- [/docs/NAVIGATION_AND_STATE.md](../../docs/NAVIGATION_AND_STATE.md) - State management
- [domain/painting/README.md](../../domain/painting/README.md) - Painting entities
- [feature/paintingdetail/README.md](../paintingdetail/README.md) - Detail view
- [feature/common/README.md](../common/README.md) - AspectRatioConstants