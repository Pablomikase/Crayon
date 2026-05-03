# App Module

Single-Activity orchestration: navigation, DI, Room database,
sync, FCM bootstrap.

## Responsibilities

- Hosts the `NavHost` and the first-launch notification permission flow
- Initializes Koin with all repository implementations and ViewModels
- Owns the Room database (`CrayonDataBase`, `CrayonDAO`, migrations)
- Runs background sync via WorkManager
- Bootstraps Firebase Cloud Messaging (channel + topic subscription)

## Source Layout

```
app/src/main/java/com/pdaa/crayon/
├── CrayonApp.kt          # Application: Koin, Timber, FCM, WorkManager bootstrap
├── MainActivity.kt       # Single Activity + NavHost + notification permission UI
├── database/
│   ├── CrayonDataBase.kt        # @Database(version = 10), all migrations registered
│   ├── CrayonDAO.kt             # All DAO queries (paintings, drawings, manifest, prefs)
│   ├── migrations/              # 9 migrations (1→2 ... 9→10)
│   ├── models/                  # Room entities + DB↔UI mappers
│   └── repository/              # PaintingLocal, DrawingLocal, DrawingCatalog,
│                                # DrawingDownloadManager, UserPreferences
├── di/                          # NetworkModule, SyncModule, AnalyticsModule
├── sync/                        # SyncManager, downloaders, storage, validation, worker
└── utils/                       # Constants, etc.
```

For data-layer details (DAO, soft-delete, migrations) see
[/docs/DATA_PERSISTENCE.md](../docs/DATA_PERSISTENCE.md).

## Navigation

Routes are documented in
[/docs/NAVIGATION_AND_STATE.md](../docs/NAVIGATION_AND_STATE.md):
`dashboard`, `canvas/blank`, `canvas/{drawingIndex}` and `painting/{paintingId}`.

The `canvas/{drawingIndex}` route does extra work: when the chosen template is
remote and not yet on disk, `MainActivity` inserts `DrawingLoadingScreen`
(driven by `DrawingDownloadManager`) before the actual `CanvasScreen`.

## Dependency Injection (Koin)

`CrayonApp` registers a single `appModule` plus three feature modules:
`networkModule`, `syncModule`, `analyticsModule`.

```kotlin
val appModule = module {
    // Database
    single { getDataBase(this@CrayonApp).crayonDAO() }

    // Repositories (interfaces from :domain:*)
    single { PaintingLocalRepository(get(), androidContext()) as PaintingDataSource }
    single { DrawingLocalRepositoryImpl(get(), get()) as DrawingLocalDataSource }
    single { DrawingCatalogRepositoryImpl() as DrawingCatalogRepository }
    single { DrawingDownloadManagerImpl(get(), get()) as DrawingDownloadManager }

    // User preferences (also exposed as the domain interface)
    single { UserPreferencesRepository(get(), androidContext()) }
    single<UserPreferencesDataSource> { get<UserPreferencesRepository>() }

    // Notification permission helper (uses UserPreferencesDataSource)
    single { NotificationPermissionManager(androidContext(), get()) }

    // Use cases
    factory { CalculateAspectRatioUseCase() }

    // ViewModels (Dashboard, Editor, Paintings, PaintingDetail, Home)
    viewModel { /* ... */ }
}

startKoin {
    androidContext(this@CrayonApp)
    modules(appModule, networkModule, syncModule, analyticsModule)
}
```

## Startup Sequence

`CrayonApp.onCreate()`:

1. Plant Timber (debug only).
2. Create FCM notification channel and subscribe the device to the
   `new_drawings` topic.
3. Build `appModule` and start Koin.
4. **Migrate legacy SharedPreferences → Room** via
   `UserPreferencesRepository.migrateFromSharedPreferences()`.
5. Schedule the **initial** and **weekly** background sync with
   `WorkManagerInitializer`.

## Sync

`sync/` contains the WorkManager worker, downloaders (`FileDownloader`,
`ThumbnailDownloader`), storage helpers, checksum validation, and the
`DrawingSyncManagerImpl` / `ManifestRepositoryImpl` / `RemoteDrawingRepositoryImpl`
implementations of the `:domain:sync` contracts.

## Dependencies

- All `:feature:*` modules (including `:feature:notifications`)
- All `:domain:*` modules
- `:data:network`
- Compose, Compose Navigation, Room, Koin, Firebase, WorkManager, Lottie, Glide,
  Retrofit + OkHttp + kotlinx.serialization, Timber, DataStore (preferences)

## See Also

- [/docs/NAVIGATION_AND_STATE.md](../docs/NAVIGATION_AND_STATE.md)
- [/docs/DATA_PERSISTENCE.md](../docs/DATA_PERSISTENCE.md)
- [/docs/ARCHITECTURE.md](../docs/ARCHITECTURE.md)
- [/feature/notifications/README.md](../feature/notifications/README.md)
