# Domain: Drawing

This module contains drawing domain entities and repository contracts.

## Purpose

This is a **pure Kotlin module** (no Android dependencies) that defines:
- Drawing entities (Drawing, DrawingUI, DrawingDownloadState)
- Repository interface contracts (DrawingLocalDataSource, DrawingCatalogRepository, DrawingDownloadManager)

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
| `entity/Drawing.kt` | Core drawing entity |
| `entity/DrawingUI.kt` | UI-friendly drawing model |
| `entity/BlankDrawing.kt` | Factory for the no-template (free-draw) canvas |
| `entity/DrawingDownloadState.kt` | Download state tracking |

### Repository Interfaces

| File | Purpose |
|------|---------|
| `data/DrawingLocalDataSource.kt` | Local storage contract |
| `data/DrawingCatalogRepository.kt` | Catalog contract |
| `data/DrawingDownloadManager.kt` | Download manager contract |

## Interface Examples

### DrawingLocalDataSource

```kotlin
interface DrawingLocalDataSource {
    suspend fun getAllDrawings(): Flow<List<DrawingUI>>
    suspend fun saveDrawing(drawing: DrawingUI)
    suspend fun deleteDrawing(drawingId: String)
}
```

**Implemented by**: `app/database/repository/DrawingLocalRepositoryImpl.kt`

### DrawingCatalogRepository

```kotlin
interface DrawingCatalogRepository {
    suspend fun fetchManifest(): Result<List<DrawingCategory>>
    suspend fun getDrawingsByCategory(category: String): Flow<List<DrawingUI>>
}
```

**Implemented by**: `data/network/...`

## Dependencies

**Project Modules**: None (pure Kotlin)

**External Libraries**:
- Kotlin Standard Library
- Kotlinx Coroutines (for Flow)

## Usage in ViewModels

```kotlin
class DashboardViewModel(
    private val drawingDataSource: DrawingLocalDataSource  // Interface from this module
) : ViewModel() {

    val drawings = drawingDataSource.getAllDrawings()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}
```

## Testing

Unit tests for domain entities can be written without Android framework:

```kotlin
@Test
fun `DrawingUI validation fails when id is empty`() {
    val drawing = DrawingUI(id = "", name = "Test", ...)
    assertFalse(drawing.isValid())
}
```

## See Also

- [/docs/ARCHITECTURE.md](../../docs/ARCHITECTURE.md) - Domain layer in Clean Architecture
- [/docs/DATA_PERSISTENCE.md](../../docs/DATA_PERSISTENCE.md) - Repository pattern
- [app/README.md](../../app/README.md) - Repository implementations