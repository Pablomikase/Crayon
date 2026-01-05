# App Module

This is the main application module that orchestrates all features, navigation, and data persistence.

## Purpose

Responsible for:
- Single Activity with Compose Navigation
- Dependency Injection setup (Koin)
- Room database implementation
- Repository implementations
- Sync management
- Firebase configuration

## Key Files

### Application & Activity

| File | Purpose |
|------|---------|
| `CrayonApp.kt` | Application class with Koin DI setup |
| `MainActivity.kt` | Single Activity with NavHost |

### Database

| Directory/File | Purpose |
|---------------|---------|
| `database/CrayonDatabase.kt` | Room database definition |
| `database/CrayonDAO.kt` | Data Access Object |
| `database/models/` | Room entities (PaintingEntity, DrawingEntity) |
| `database/repository/` | Repository implementations |

### Dependency Injection

| Directory | Purpose |
|-----------|---------|
| `di/` | Koin module definitions |

### Sync

| Directory | Purpose |
|-----------|---------|
| `sync/` | Sync manager, workers, downloaders |

## Navigation Graph

**Implementation**: `MainActivity.kt`

### Routes

| Route | Type | Parameters | Destination |
|-------|------|------------|-------------|
| `dashboard` | Screen | None | Main dashboard (start destination) |
| `canvas/{drawingIndex}` | Screen | `drawingIndex: Int` | Drawing canvas |
| `painting/{paintingId}` | Screen | `paintingId: String` | Painting detail view |

### NavHost Setup

```kotlin
NavHost(navController, startDestination = "dashboard") {
    composable("dashboard") {
        val selectedDrawingIndex = rememberSaveable { mutableIntStateOf(0) }

        Dashboard(
            onNavigateToDrawingDesk = {
                navController.navigate("canvas/${selectedDrawingIndex.intValue}")
            },
            onNavigateToPaintingDetail = { paintingId ->
                navController.navigate("painting/$paintingId")
            },
            selectedDrawingIndex = selectedDrawingIndex,
            dashboardViewModel = dashboardViewModel
        )
    }

    composable(
        route = "canvas/{drawingIndex}",
        arguments = listOf(navArgument("drawingIndex") {
            type = NavType.IntType
            defaultValue = 0
        })
    ) { backStackEntry ->
        val drawingIndex = backStackEntry.arguments?.getInt("drawingIndex") ?: 0
        val drawings = dashboardViewModel.drawingList.collectAsState().value.data
        val drawing = drawings.getOrNull(drawingIndex)

        drawing?.let {
            CanvasScreen(
                drawing = it.asDrawing(),
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }

    composable(
        route = "painting/{paintingId}",
        arguments = listOf(navArgument("paintingId") {
            type = NavType.StringType
        })
    ) { backStackEntry ->
        val paintingId = backStackEntry.arguments?.getString("paintingId") ?: ""

        PaintingDetailScreen(
            paintingId = paintingId,
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
```

## Database Architecture

### Room Database

**Location**: `database/CrayonDatabase.kt`

```kotlin
@Database(
    entities = [
        PaintingEntity::class,
        DrawingEntity::class,
        CategoryEntity::class
    ],
    version = 4
)
abstract class CrayonDatabase : RoomDatabase() {
    abstract fun crayonDAO(): CrayonDAO
}
```

**Key Characteristics**:
- ✅ All operations are `suspend` or return `Flow`
- ✅ **NO** `.allowMainThreadQueries()`
- ✅ Migrations for schema changes
- ✅ Reactive queries with Flow

### DAO

**Location**: `database/CrayonDAO.kt`

```kotlin
@Dao
interface CrayonDAO {
    @Query("SELECT * FROM paintings")
    fun getPaintings(): Flow<List<PaintingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPainting(painting: PaintingEntity)

    @Query("SELECT * FROM drawings")
    fun getDrawings(): Flow<List<DrawingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrawing(drawing: DrawingEntity)
}
```

### Repository Implementations

**Location**: `database/repository/`

| Repository | Implements | Purpose |
|------------|-----------|---------|
| `PaintingLocalRepository.kt` | `PaintingDataSource` (domain) | Paintings CRUD |
| `DrawingLocalRepositoryImpl.kt` | `DrawingLocalDataSource` (domain) | Drawings CRUD |

**Example**:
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
}
```

## Dependency Injection (Koin)

**Location**: `CrayonApp.kt`

### Koin Modules

```kotlin
val appModule = module {
    // Database
    single {
        Room.databaseBuilder(androidContext(), CrayonDatabase::class.java, "crayon-db")
            .addMigrations(MIGRATION_3_4)
            .build()
    }
    single { get<CrayonDatabase>().crayonDAO() }

    // Repositories
    single<PaintingDataSource> { PaintingLocalRepository(get()) }
    single<DrawingLocalDataSource> { DrawingLocalRepositoryImpl(get()) }

    // ViewModels
    viewModel { DashboardViewModel(get()) }
    viewModel { (drawing: Drawing) -> EditorViewModel(drawing, get(), get()) }
    viewModel { (paintingId: String) -> PaintingDetailViewModel(paintingId, get()) }
}
```

### Initialization

```kotlin
class CrayonApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize Koin
        startKoin {
            androidContext(this@CrayonApp)
            modules(appModule, syncModule, analyticsModule)
        }

        // Initialize Timber
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
```

## Sync Management

**Location**: `sync/`

Handles synchronization of drawings from remote backend:

### Components

| Component | Purpose |
|-----------|---------|
| `SyncManager.kt` | Orchestrates sync operations |
| `download/ThumbnailDownloader.kt` | Downloads drawing thumbnails |
| `worker/SyncWorker.kt` | Background sync with WorkManager |
| `storage/` | Local file storage management |
| `validation/` | Validates downloaded content |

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

## Dependencies

**Project Modules**:
- All `:feature:*` modules
- All `:domain:*` modules
- `:data:network`

**External Libraries**:
- Jetpack Compose
- Compose Navigation
- Room
- Koin
- Firebase (Analytics, Crashlytics)
- WorkManager (for background sync)
- Coil
- Lottie
- Timber

## Testing

### Instrumented Tests

**Location**: `src/androidTest/`

Example: `DashboardInstrumentedTest.kt`

```kotlin
@Test
fun dashboard_displaysBottomNavigation() {
    composeTestRule.setContent {
        CrayonTheme {
            Dashboard(...)
        }
    }

    composeTestRule.onNodeWithText("Drawings").assertIsDisplayed()
    composeTestRule.onNodeWithText("Paintings").assertIsDisplayed()
}
```

## See Also

- [/docs/NAVIGATION_AND_STATE.md](../docs/NAVIGATION_AND_STATE.md) - Navigation implementation
- [/docs/DATA_PERSISTENCE.md](../docs/DATA_PERSISTENCE.md) - Room database
- [/docs/ARCHITECTURE.md](../docs/ARCHITECTURE.md) - App module in architecture
- [/docs/MODULES.md](../docs/MODULES.md) - All modules overview