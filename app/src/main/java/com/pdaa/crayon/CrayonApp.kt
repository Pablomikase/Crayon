package com.pdaa.crayon

import android.app.Application
import com.pdaa.crayon.canvas.EditorViewModel
import com.pdaa.crayon.dashboard.DashboardViewModel
import com.pdaa.crayon.database.CrayonDataSource
import com.pdaa.crayon.database.CrayonLocalRepository
import com.pdaa.crayon.database.getDataBase
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.context.startKoin
import org.koin.dsl.module

class CrayonApp : Application() {
    override fun onCreate() {
        super.onCreate()

        val appModule = module {
            single { getDataBase(this@CrayonApp).crayonDAO() }
            single { CrayonLocalRepository(get()) as CrayonDataSource }
            viewModel {
                EditorViewModel(
                    applicationContext,
                    get() as CrayonDataSource
                )
            }
            viewModel {
                DashboardViewModel(
                    applicationContext,
                    get() as CrayonDataSource
                )
            }
        }
        startKoin {
            androidContext(this@CrayonApp)
            modules(appModule)
        }
    }
}