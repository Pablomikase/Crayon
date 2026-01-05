# Domain: Painting

This module contains painting domain entities and repository contracts.

## Purpose

This is a **pure Kotlin module** (no Android dependencies) that defines:
- Painting entities (PaintingUI)
- Repository interface contract (PaintingDataSource)

## Architecture

This module is part of the **Domain Layer** in Clean Architecture:
- Contains business logic and entities
- Defines interfaces (contracts) for data sources
- **No dependencies** on other layers (Data or Presentation)
- Pure Kotlin - can be tested without Android framework

## Files

### Entities

| File | Purpose |
|------|---------|
| `entity/PaintingUI.kt` | Painting entity with metadata |

### Repository Interfaces

| File | Purpose |
|------|---------|
| `data/PaintingDataSource.kt` | Repository contract for painting persistence |

## Interface Example

### PaintingDataSource

```kotlin
interface PaintingDataSource {
    suspend fun getAllPaintings(): Flow<List<PaintingUI>>
    suspend fun getPaintingById(id: String): PaintingUI?
    suspend fun savePainting(painting: PaintingUI)
    suspend fun deletePainting(paintingId: String)
}
```

**Implemented by**: `app/database/repository/PaintingLocalRepository.kt`

## Entity Structure

```kotlin
data class PaintingUI(
    val id: String,
    val imagePath: String,
    val drawingType: String,
    val createdAt: LocalDateTime,
    val thumbnailPath: String?
)
```

## Dependencies

**Project Modules**: None (pure Kotlin)

**External Libraries**:
- Kotlin Standard Library
- Kotlinx Coroutines (for Flow)

## Usage in ViewModels

```kotlin
class PaintingsViewModel(
    private val paintingDataSource: PaintingDataSource  // Interface from this module
) : ViewModel() {

    val paintings = paintingDataSource.getAllPaintings()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun deletePainting(paintingId: String) {
        viewModelScope.launch {
            paintingDataSource.deletePainting(paintingId)
        }
    }
}
```

## Testing

Unit tests for domain entities:

```kotlin
@Test
fun `PaintingUI creation succeeds with valid data`() {
    val painting = PaintingUI(
        id = "1",
        imagePath = "/path/to/image.png",
        drawingType = "cat",
        createdAt = LocalDateTime.now(),
        thumbnailPath = "/path/to/thumb.png"
    )

    assertEquals("1", painting.id)
    assertEquals("cat", painting.drawingType)
}
```

## See Also

- [/docs/ARCHITECTURE.md](../../docs/ARCHITECTURE.md) - Domain layer in Clean Architecture
- [/docs/DATA_PERSISTENCE.md](../../docs/DATA_PERSISTENCE.md) - Repository pattern
- [app/README.md](../../app/README.md) - Repository implementations
- [feature/paintings/README.md](../../feature/paintings/README.md) - Paintings gallery feature