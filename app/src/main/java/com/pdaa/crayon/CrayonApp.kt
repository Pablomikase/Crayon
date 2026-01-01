package com.pdaa.crayon

import android.app.Application
import com.pdaa.crayon.paintingcanvas.EditorViewModel
import com.pdaa.crayon.data.DrawingCatalogRepository
import com.pdaa.crayon.data.DrawingDownloadManager
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.database.repository.DrawingCatalogRepositoryImpl
import com.pdaa.crayon.database.repository.DrawingDownloadManagerImpl
import com.pdaa.crayon.database.repository.PaintingLocalRepository
import com.pdaa.crayon.database.getDataBase
import com.pdaa.crayon.database.repository.DrawingLocalRepositoryImpl
import com.pdaa.crayon.di.analyticsModule
import com.pdaa.crayon.di.networkModule
import com.pdaa.crayon.di.syncModule
import com.pdaa.crayon.sync.worker.WorkManagerInitializer
import com.pdaa.crayon.ui.DashboardViewModel
import com.pdaa.crayon.paintings.PaintingsViewModel
import com.pdaa.crayon.paintingcanvas.usecase.CalculateAspectRatioUseCase
import com.pdaa.crayon.paintingdetail.PaintingDetailViewModel
import com.pdaa.crayon.home.HomeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.context.startKoin
import org.koin.dsl.module
import timber.log.Timber

class CrayonApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging (DEBUG builds only)
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        val appModule = module {
            // Data Layer
            single { getDataBase(this@CrayonApp).crayonDAO() }
            single { PaintingLocalRepository(get(), androidContext()) as PaintingDataSource }
            single { DrawingCatalogRepositoryImpl() as DrawingCatalogRepository }
            single { DrawingLocalRepositoryImpl(get(), get()) as DrawingLocalDataSource }
            single {
                DrawingDownloadManagerImpl(
                    remoteDrawingDataSource = get(),
                    drawingLocalDataSource = get()
                ) as DrawingDownloadManager
            }

            // Use Cases
            factory { CalculateAspectRatioUseCase() }

            // ViewModels
            viewModel { params ->
                EditorViewModel(
                    androidContext(),
                    get(),
                    params.get(),
                    get(),
                    get() // AnalyticsManager
                )
            }

            viewModel {
                DashboardViewModel(
                    androidContext(),
                    get() as DrawingLocalDataSource,
                    get() as DrawingCatalogRepository,
                    get(), // DrawingSyncManager from syncModule
                    get(), // DrawingDownloadManager
                    get()  // AnalyticsManager
                )
            }

            viewModel {
                PaintingsViewModel(
                    get() as PaintingDataSource,
                    get() as DrawingLocalDataSource,
                    get() // AnalyticsManager
                )
            }

            viewModel { params ->
                PaintingDetailViewModel(
                    get() as PaintingDataSource,
                    params.get(),
                    get() // AnalyticsManager
                )
            }

            viewModel {
                HomeViewModel(
                    get() as PaintingDataSource,
                    get() as DrawingLocalDataSource,
                    get(),
                    get() // AnalyticsManager
                )
            }
        }
        startKoin {
            androidContext(this@CrayonApp)
            modules(
                appModule,
                networkModule,
                syncModule,
                analyticsModule
            )
        }

        // Schedule initial sync (runs once on first app open or when network available)
        WorkManagerInitializer.scheduleInitialSync(this)

        // Schedule weekly background sync (runs periodically)
        WorkManagerInitializer.scheduleWeeklySync(this)

        Timber.d("CrayonApp: Initialized with WorkManager sync scheduled")
    }
}