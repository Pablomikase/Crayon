# Data Persistence

This document describes data persistence strategies in Crayon using Room database and repository pattern.

## Overview

Crayon uses **Room** as the local database solution, following the **Repository Pattern** to abstract data access from the rest of the application.

---

## Architecture

```
ViewModel
    │
    │ depends on
    ▼
Repository Interface (domain layer)
    │
    │ implemented by
    ▼
Repository Implementation (app/database/repository)
    │
    │ uses
    ▼
DAO (app/database/CrayonDAO.kt)
    │
    │ queries
    ▼
Room Database (app/database/CrayonDatabase.kt)
```

---

## Room Database

**Location**: `app/database/CrayonDataBase.kt`

```kotlin
@Database(
    version = 10,
    entities = [
        PaintingDB::class,
        DrawingDB::class,
        ManifestMetadataDB::class,
        CategoryDB::class,
        UserPreferencesDB::class
    ],
    exportSchema = false
)
abstract class CrayonDataBase : RoomDatabase() {
    abstract fun crayonDAO(): CrayonDAO
}
```

The instance is built via `getDataBase(context)` which registers all
migrations from `1→2` through `9→10`. Destructive fallback is **disabled** —
user data must always survive an upgrade.

### Key Characteristics

- ✅ All DAO methods are `suspend` or return `Flow`
- ✅ **NO** `.allowMainThreadQueries()` - all operations are async
- ✅ Migrations handle every schema change (no destructive fallback)
- ✅ Supports reactive queries with Flow
- ✅ **Soft-delete** for paintings (`isDeleted` + `deletedAt`) so we can
  reconcile remote vs local without losing the user's work

---

## Data Access Object (DAO)

**Location**: `app/database/CrayonDAO.kt`

```kotlin
@Dao
interface CrayonDAO {
    // Paintings — soft-delete aware
    @Query("SELECT * FROM painting WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun getPaintings(): Flow<List<PaintingDB>>

    @Query("SELECT * FROM painting WHERE id = :paintingId LIMIT 1")
    suspend fun getPaintingById(paintingId: String): PaintingDB?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePainting(painting: PaintingDB)

    @Query("UPDATE painting SET isDeleted = 1, deletedAt = :timestamp WHERE id = :paintingId")
    suspend fun softDeletePainting(paintingId: String, timestamp: Long)

    @Query("DELETE FROM painting WHERE isDeleted = 1 AND deletedAt < :cutoffTime")
    suspend fun cleanupDeletedPaintings(cutoffTime: Long): Int

    // Drawings (templates) — `upsert` is used by sync
    @Query("SELECT * FROM drawing ORDER BY id ASC")
    fun getDrawings(): Flow<List<DrawingDB>>

    @Upsert
    suspend fun upsertDrawings(drawings: List<DrawingDB>)

    // Manifest, categories, user preferences
    @Upsert suspend fun upsertManifestMetadata(metadata: ManifestMetadataDB)
    @Upsert suspend fun upsertCategories(categories: List<CategoryDB>)
    @Upsert suspend fun upsertUserPreferences(preferences: UserPreferencesDB)

    @Query("UPDATE user_preferences SET drawingSaveCount = drawingSaveCount + 1 WHERE id = 1")
    suspend fun incrementDrawingSaveCount()

    @Query("UPDATE user_preferences SET firstLaunchCompleted = 1 WHERE id = 1")
    suspend fun markFirstLaunchCompleted()
}
```

(Truncated — see `app/src/main/java/.../database/CrayonDAO.kt` for the full DAO.)

### Best Practices

#### Use Flow for Queries

```kotlin
// ✅ GOOD - Returns Flow for reactive updates
@Query("SELECT * FROM paintings")
fun getPaintings(): Flow<List<PaintingEntity>>

// ❌ BAD - Blocks thread, no reactivity
@Query("SELECT * FROM paintings")
fun getPaintings(): List<PaintingEntity>
```

#### Use suspend for Mutations

```kotlin
// ✅ GOOD - Async operation
@Insert
suspend fun insertPainting(painting: PaintingEntity)

// ❌ BAD - Blocks thread
@Insert
fun insertPainting(painting: PaintingEntity)
```

---

## Repository Pattern

### Domain Interface (Contract)

**Location**: `domain/painting/data/PaintingDataSource.kt`

```kotlin
interface PaintingDataSource {
    fun getAllPaintings(): Flow<List<PaintingUI>>
    suspend fun getPaintingById(paintingId: String): PaintingUI?
    suspend fun savePainting(painting: PaintingUI)
    suspend fun deletePainting(paintingId: String)
    suspend fun deletePaintings(paintingIds: List<String>)
    suspend fun cleanupOldDeletedPaintings(olderThanDays: Int = 30): Int
}
```

A sibling `UserPreferencesDataSource` lives in the same domain module and is
implemented by `app/database/repository/UserPreferencesRepository.kt`.

**Why in domain?**
- Pure Kotlin module (no Android dependencies)
- ViewModels depend on interface, not implementation
- Easy to swap implementations (Room → Realm, etc.)

### Repository Implementation

**Location**: `app/database/repository/PaintingLocalRepository.kt`

```kotlin
class PaintingLocalRepository(
    private val crayonDAO: CrayonDAO
): PaintingDataSource {
    override suspend fun getAllPaintings(): Flow<List<PaintingUI>> {
        return crayonDAO.getPaintings().map { entities ->
            entities.map { it.asUIModel() }
        }
    }

    override suspend fun savePainting(painting: PaintingUI) {
        crayonDAO.insertPainting(painting.asEntity())
    }

    override suspend fun deletePainting(paintingId: String) {
        // Implementation
    }
}
```

**Key Responsibilities**:
- Implements domain interface
- Converts between Entity (database model) and UI model
- Handles Room operations

---

## Entities vs UI Models

### Database Entities

**Location**: `app/database/models/`

| File | Table | Purpose |
|------|-------|---------|
| `PaintingDB.kt` | `painting` | User-created paintings (soft-delete) |
| `DrawingDB.kt` | `drawing` | Drawing templates (local + remote) |
| `CategoryDB.kt` | `category` | Drawing categories |
| `ManifestMetadataDB.kt` | `manifest_metadata` | Last manifest version + sync time |
| `UserPreferencesDB.kt` | `user_preferences` | Single-row user prefs |

### UI Model

**Location**: `domain/painting/entity/PintingUI.kt`

```kotlin
data class PaintingUI(
    val id: String,
    val name: String,
    val displayName: String = "",
    val thumbnailPath: String = "",
    val width: Int,
    val height: Int,
    val isLandscape: Boolean,
    val drawingName: String,
    val path: String,
    val version: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val aspectRatio: Float = 0.8f
)
```

Mappers between `PaintingDB` ↔ `PaintingUI` live next to the entity in
`app/database/models/`.

---

## Database Migrations

The DB is currently at **version 10**. All migrations from 1→10 are registered
in `getDataBase(context)` in `app/database/CrayonDataBase.kt`. Destructive
fallback is **off** — every schema change must ship with a migration.

```kotlin
Room.databaseBuilder(context, CrayonDataBase::class.java, "crayon.db")
    .addMigrations(
        DatabaseMigrations.MIGRATION_1_2,
        // ...
        DatabaseMigrations.MIGRATION_9_10,
    )
    .build()
```

**Critical**: test migrations on real data — losing user paintings is a
trust-breaking event for the audience.

---

## Sync Strategy

### Remote Data Source

**Location**: `data/network/`

The app can sync drawings from a remote backend:

```kotlin
interface DrawingCatalogRepository {
    suspend fun fetchManifest(): Result<List<DrawingCategory>>
    suspend fun downloadDrawing(drawingId: String): Result<File>
}
```

### Sync Flow

```
1. Fetch manifest from backend
    │
    ▼
2. Compare with local cache
    │
    ▼
3. Download missing/updated drawings
    │
    ▼
4. Save to Room database
    │
    ▼
5. Notify UI via Flow
```

**Implementation**: `app/sync/SyncManager.kt`

---

## Cache Policies

### Paintings (User-Created)

- **Storage**: Room database + local file system
- **Lifetime**: Permanent (until user deletes)
- **Image files**: Stored in `app.filesDir/paintings/`

### Drawings (Templates)

- **Storage**: Room database (metadata) + local file system (SVG files)
- **Lifetime**: Updated on sync
- **Image files**: Stored in `app.filesDir/drawings/`
- **Remote source**: Can be downloaded from backend

### Thumbnails

- **Storage**: Local file system
- **Lifetime**: Cached permanently
- **Generated**: On painting save

---

## Offline-First Approach

Crayon follows an offline-first strategy:

1. **Always read from local database first**
2. **Background sync** to fetch remote updates
3. **Optimistic UI updates** (save locally, sync later)
4. **Conflict resolution**: Local changes always win

---

## Dependency Injection (Koin)

Repositories are provided via Koin:

```kotlin
// In CrayonApp.kt
module {
    single { getDataBase(this@CrayonApp).crayonDAO() }

    single { PaintingLocalRepository(get(), androidContext()) as PaintingDataSource }
    single { DrawingLocalRepositoryImpl(get(), get()) as DrawingLocalDataSource }
    single { DrawingCatalogRepositoryImpl() as DrawingCatalogRepository }
    single { DrawingDownloadManagerImpl(get(), get()) as DrawingDownloadManager }

    single { UserPreferencesRepository(get(), androidContext()) }
    single<UserPreferencesDataSource> { get<UserPreferencesRepository>() }
}
```

`UserPreferencesRepository.migrateFromSharedPreferences()` runs once at
app startup so legacy SharedPreferences values land in Room.

---

## Best Practices

### 1. Always Use Async Operations

```kotlin
// ✅ GOOD
viewModelScope.launch {
    val paintings = paintingDataSource.getAllPaintings().first()
}

// ❌ BAD - Blocks main thread
val paintings = runBlocking {
    paintingDataSource.getAllPaintings().first()
}
```

### 2. Use Flow for Reactive Queries

```kotlin
// ✅ GOOD - UI updates automatically
val paintings = paintingDataSource.getAllPaintings()
    .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

// ❌ BAD - Manual refresh needed
val paintings = paintingDataSource.getAllPaintingsOnce()
```

### 3. Handle Errors Gracefully

```kotlin
viewModelScope.launch {
    try {
        paintingDataSource.savePainting(painting)
        _uiState.value = UiState.Success
    } catch (e: Exception) {
        _uiState.value = UiState.Error(e.message ?: "Unknown error")
        Timber.e(e, "Failed to save painting")
    }
}
```

---

## See Also

- [ARCHITECTURE.md](ARCHITECTURE.md) - Data layer in Clean Architecture
- [app/README.md](../app/README.md) - Database implementation
- [domain/painting/README.md](../domain/painting/README.md) - PaintingDataSource interface
- [data/network/README.md](../data/network/README.md) - Remote data source