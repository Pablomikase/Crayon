# Feature: Painting Detail

This module provides a full-screen detail view of individual paintings.

## Purpose

Displays:
- Full-screen painting image
- Painting metadata (creation date, drawing type)
- Navigation back to gallery

## Key Files

| File | Purpose |
|------|---------|
| `PaintingDetailScreen.kt` | Full-screen painting composable |
| `PaintingDetailViewModel.kt` | State management and data loading |

## State Management

Uses **sealed classes** for mutually exclusive states:

```kotlin
sealed class PaintingDetailState {
    data object Loading : PaintingDetailState()
    data class Success(val painting: PaintingUI) : PaintingDetailState()
    data class Error(val message: String) : PaintingDetailState()
}
```

**Why sealed classes?**
- States are mutually exclusive (Loading OR Success OR Error)
- Pattern matching with `when` exhaustiveness
- Type-safe state handling

## Navigation

**Route**: `painting/{paintingId}`

**Parameters**:
- `paintingId: String` - ID of the painting to display

**Navigation from Paintings Gallery**:
```kotlin
navController.navigate("painting/$paintingId")
```

**Navigation back**:
```kotlin
PaintingDetailScreen(
    paintingId = paintingId,
    onNavigateBack = { navController.popBackStack() }
)
```

## Image Loading

Uses **Coil AsyncImage** for efficient image loading:

```kotlin
AsyncImage(
    model = painting.imagePath,
    contentDescription = painting.drawingType,
    modifier = Modifier.fillMaxSize(),
    contentScale = ContentScale.Fit
)
```

## Dependencies

**Project Modules**:
- `:feature:common` - Theme
- `:domain:painting` - PaintingUI, PaintingDataSource

**External Libraries**:
- Jetpack Compose
- Coil (image loading)
- Koin (DI)

## Usage Example

```kotlin
@Composable
fun PaintingDetailScreen(
    paintingId: String,
    onNavigateBack: () -> Unit,
    viewModel: PaintingDetailViewModel = koinViewModel { parametersOf(paintingId) }
) {
    val state by viewModel.state.collectAsState()

    when (state) {
        is PaintingDetailState.Loading -> LoadingIndicator()
        is PaintingDetailState.Success -> {
            val painting = (state as PaintingDetailState.Success).painting
            // Display painting
        }
        is PaintingDetailState.Error -> ErrorMessage()
    }
}
```

## Testing

```kotlin
@Test
fun `loads painting on init`() = runTest {
    // Arrange
    val painting = PaintingUI(id = "1", ...)
    coEvery { paintingDataSource.getPaintingById("1") } returns painting

    // Act
    val viewModel = PaintingDetailViewModel("1", paintingDataSource)

    // Assert
    assertTrue(viewModel.state.value is PaintingDetailState.Success)
}
```

## See Also

- [/docs/NAVIGATION_AND_STATE.md](../../docs/NAVIGATION_AND_STATE.md) - State patterns
- [domain/painting/README.md](../../domain/painting/README.md) - Painting entities
- [feature/paintings/README.md](../paintings/README.md) - Paintings gallery