# Domain: Sync

This module contains sync-related domain entities and contracts.

## Purpose

This is a **pure Kotlin module** (no Android dependencies) that defines:
- Sync entities (SyncResult, DrawingCategory)
- Sync-related domain models

## Architecture

This module is part of the **Domain Layer** in Clean Architecture:
- Contains sync business logic and entities
- Defines data models for synchronization
- **No dependencies** on other layers (Data or Presentation)
- Pure Kotlin - can be tested without Android framework

## Files

### Entities

| File | Purpose |
|------|---------|
| `entity/SyncResult.kt` | Result of a sync operation |
| `entity/SyncStatus.kt` | Per-drawing sync status |
| `entity/DrawingCategory.kt` | Category grouping for drawings |
| `entity/DrawingManifest.kt` | Top-level manifest with versioning |
| `entity/RemoteDrawing.kt` | Remote-drawing metadata used during sync |

### Contracts

| File | Purpose |
|------|---------|
| `data/DrawingSyncManager.kt` | Orchestrates the sync pipeline |
| `data/ManifestDataSource.kt` | Fetches the manifest from a backend |
| `data/RemoteDrawingDataSource.kt` | Downloads SVGs / thumbnails |

Implementations live in `:app/sync/` and `:data:network`.

## Dependencies

**Project Modules**: None (pure Kotlin)

**External Libraries**:
- Kotlin Standard Library

## Usage

This module is used by:
- Sync manager in app module
- Network data source for fetching categories
- ViewModels that display sync status

```kotlin
class SyncManager(
    private val catalogRepository: DrawingCatalogRepository
) {
    suspend fun syncDrawings(): SyncResult {
        return try {
            val categories = catalogRepository.fetchManifest()
            // Sync logic...
            SyncResult.Success(itemsUpdated = categories.size)
        } catch (e: Exception) {
            SyncResult.Failure(e)
        }
    }
}
```

## Testing

```kotlin
@Test
fun `SyncResult Success contains updated count`() {
    val result = SyncResult.Success(itemsUpdated = 5)
    assertTrue(result is SyncResult.Success)
    assertEquals(5, result.itemsUpdated)
}
```

## See Also

- [/docs/ARCHITECTURE.md](../../docs/ARCHITECTURE.md) - Domain layer
- [/docs/DATA_PERSISTENCE.md](../../docs/DATA_PERSISTENCE.md) - Sync strategy
- [data/network/README.md](../../data/network/README.md) - Network sync implementation
- [app/README.md](../../app/README.md) - Sync manager