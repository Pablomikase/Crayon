package com.pdaa.crayon

import android.app.Application
import com.pdaa.crayon.canvas.EditorViewModel
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.PaintingDataSource

import com.pdaa.crayon.database.repository.PaintingLocalRepository
import com.pdaa.crayon.database.getDataBase
import com.pdaa.crayon.database.repository.DrawingLocalRepositoryImpl
import com.pdaa.crayon.ui.DashboardViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.context.startKoin
import org.koin.dsl.module

class CrayonApp : Application() {
    override fun onCreate() {
        super.onCreate()

        val appModule = module {
            single { getDataBase(this@CrayonApp).crayonDAO() }
            single { PaintingLocalRepository(get()) as DrawingLocalDataSource }

            single { DrawingLocalRepositoryImpl(get()) as PaintingDataSource }

            viewModel {
                EditorViewModel(
                    applicationContext,
                    get() as PaintingLocalRepository
                )
            }



            viewModel {
                DashboardViewModel(
                    applicationContext,
                    get() as PaintingDataSource,
                    get() as DrawingLocalDataSource
                )
            }
        }
        startKoin {
            androidContext(this@CrayonApp)
            modules(appModule)
        }
    }
}