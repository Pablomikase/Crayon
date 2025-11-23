package com.pdaa.crayon

import android.app.Application
import com.pdaa.crayon.paintingcanvas.EditorViewModel
import com.pdaa.crayon.data.DrawingCatalogRepository
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.database.repository.DrawingCatalogRepositoryImpl
import com.pdaa.crayon.database.repository.PaintingLocalRepository
import com.pdaa.crayon.database.getDataBase
import com.pdaa.crayon.database.repository.DrawingLocalRepositoryImpl
import com.pdaa.crayon.ui.DashboardViewModel
import com.pdaa.crayon.paintings.PaintingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.context.startKoin
import org.koin.dsl.module

class CrayonApp : Application() {
    override fun onCreate() {
        super.onCreate()

        val appModule = module {
            single { getDataBase(this@CrayonApp).crayonDAO() }
            single { PaintingLocalRepository(get(), androidContext()) as PaintingDataSource }

            single { DrawingCatalogRepositoryImpl() as DrawingCatalogRepository }
            single { DrawingLocalRepositoryImpl(get(), get()) as DrawingLocalDataSource }

            viewModel { params ->
                EditorViewModel(
                    androidContext(),
                    get(),
                    params.get()
                )
            }

            viewModel {
                DashboardViewModel(
                    androidContext(),
                    get() as DrawingLocalDataSource,
                    get() as DrawingCatalogRepository
                )
            }

            viewModel {
                PaintingsViewModel(
                    get() as PaintingDataSource,
                    get() as DrawingCatalogRepository
                )
            }
        }
        startKoin {
            androidContext(this@CrayonApp)
            modules(appModule)
        }
    }
}