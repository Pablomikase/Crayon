# Domain: Painting

Pure Kotlin module with painting + user-preferences entities and the
contracts that feature/data layers must implement.

## Purpose

- Painting entity (`PaintingUI`) and its repository contract (`PaintingDataSource`)
- User-preferences entity and contract used by the notification flow and
  the editor (save count, first-launch flag, last prompt counter)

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
| `entity/PintingUI.kt` | `PaintingUI` — single painting row |
| `entity/UserPreferences.kt` | App-wide user preferences (single row) |

### Repository Interfaces

| File | Purpose |
|------|---------|
| `data/PaintingDataSource.kt` | CRUD + soft-delete + cleanup contract |
| `data/UserPreferencesDataSource.kt` | Read/update user preferences |

## Contracts

```kotlin
interface PaintingDataSource {
    fun getAllPaintings(): Flow<List<PaintingUI>>
    suspend fun getPaintingById(paintingId: String): PaintingUI?
    suspend fun savePainting(painting: PaintingUI)
    suspend fun deletePainting(paintingId: String)
    suspend fun deletePaintings(paintingIds: List<String>)
    suspend fun cleanupOldDeletedPaintings(olderThanDays: Int = 30): Int
}

interface UserPreferencesDataSource {
    suspend fun getUserPreferences(): UserPreferences
    suspend fun markFirstLaunchCompleted()
    suspend fun incrementDrawingSaveCount(): Int
    suspend fun updateLastNotificationPromptSaveCount(saveCount: Int)
}
```

**Implemented by**:
- `app/database/repository/PaintingLocalRepository.kt`
- `app/database/repository/UserPreferencesRepository.kt`

## Entities

```kotlin
data class PaintingUI(
    val id: String,                    // UUID
    val name: String,                  // Filename base
    val displayName: String = "",      // User-visible name
    val thumbnailPath: String = "",
    val width: Int,
    val height: Int,
    val isLandscape: Boolean,
    val drawingName: String,
    val path: String,                  // Full image path
    val version: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val aspectRatio: Float = 0.8f,     // Default 4:5 portrait
)

data class UserPreferences(
    val firstLaunchCompleted: Boolean = false,
    val drawingSaveCount: Int = 0,
    val lastNotificationPromptSaveCount: Int = 0,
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