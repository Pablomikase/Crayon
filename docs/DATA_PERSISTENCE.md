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

**Location**: `app/database/CrayonDatabase.kt`

```kotlin
@Database(
    entities = [
        PaintingEntity::class,
        DrawingEntity::class,
        CategoryEntity::class
    ],
    version = 4  // Updated with migrations
)
abstract class CrayonDatabase : RoomDatabase() {
    abstract fun crayonDAO(): CrayonDAO
}
```

### Key Characteristics

- ✅ All DAO methods are `suspend` or return `Flow`
- ✅ **NO** `.allowMainThreadQueries()` - all operations are async
- ✅ Migrations handle schema changes
- ✅ Supports reactive queries with Flow

---

## Data Access Object (DAO)

**Location**: `app/database/CrayonDAO.kt`

```kotlin
@Dao
interface CrayonDAO {
    // Paintings
    @Query("SELECT * FROM paintings")
    fun getPaintings(): Flow<List<PaintingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPainting(painting: PaintingEntity)

    @Delete
    suspend fun deletePainting(painting: PaintingEntity)

    // Drawings
    @Query("SELECT * FROM drawings")
    fun getDrawings(): Flow<List<DrawingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrawing(drawing: DrawingEntity)
}
```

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
    suspend fun getAllPaintings(): Flow<List<PaintingUI>>
    suspend fun savePainting(painting: PaintingUI)
    suspend fun deletePainting(paintingId: String)
}
```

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

**Location**: `app/database/models/PaintingEntity.kt`

```kotlin
@Entity(tableName = "paintings")
data class PaintingEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "image_path") val imagePath: String,
    @ColumnInfo(name = "drawing_type") val drawingType: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "thumbnail_path") val thumbnailPath: String?
)
```

### UI Models

**Location**: `domain/painting/entity/PaintingUI.kt`

```kotlin
data class PaintingUI(
    val id: String,
    val imagePath: String,
    val drawingType: String,
    val createdAt: LocalDateTime,  // Different from Entity (Long)
    val thumbnailPath: String?
)
```

### Mappers

```kotlin
// Entity → UI Model
fun PaintingEntity.asUIModel(): PaintingUI {
    return PaintingUI(
        id = id,
        imagePath = imagePath,
        drawingType = drawingType,
        createdAt = Instant.ofEpochMilli(createdAt)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime(),
        thumbnailPath = thumbnailPath
    )
}

// UI Model → Entity
fun PaintingUI.asEntity(): PaintingEntity {
    return PaintingEntity(
        id = id,
        imagePath = imagePath,
        drawingType = drawingType,
        createdAt = createdAt
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli(),
        thumbnailPath = thumbnailPath
    )
}
```

---

## Database Migrations

When changing database schema, always provide a migration:

```kotlin
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Remove default values from columns
        database.execSQL("ALTER TABLE drawings ...")
    }
}

Room.databaseBuilder(context, CrayonDatabase::class.java, "crayon-db")
    .addMigrations(MIGRATION_3_4)
    .build()
```

**Critical**: Test migrations to prevent data loss!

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
    // Database
    single {
        Room.databaseBuilder(androidContext(), CrayonDatabase::class.java, "crayon-db")
            .build()
    }
    single { get<CrayonDatabase>().crayonDAO() }

    // Repositories
    single<PaintingDataSource> { PaintingLocalRepository(get()) }
    single<DrawingLocalDataSource> { DrawingLocalRepositoryImpl(get()) }
}
```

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