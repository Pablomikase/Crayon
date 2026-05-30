package com.pdaa.crayon.di

import com.pdaa.crayon.domain.sync.data.DrawingSyncManager
import com.pdaa.crayon.domain.sync.data.ManifestDataSource
import com.pdaa.crayon.domain.sync.data.RemoteDrawingDataSource
import com.pdaa.crayon.sync.download.FileDownloader
import com.pdaa.crayon.sync.download.ThumbnailDownloader
import com.pdaa.crayon.sync.repository.DrawingSyncManagerImpl
import com.pdaa.crayon.sync.repository.ManifestRepositoryImpl
import com.pdaa.crayon.sync.repository.RemoteDrawingRepositoryImpl
import com.pdaa.crayon.sync.storage.FileStorage
import com.pdaa.crayon.sync.storage.ThumbnailCacheMigration
import com.pdaa.crayon.sync.validation.ChecksumValidator
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Koin module for sync layer dependencies.
 * Provides all components needed for remote drawing synchronization.
 */
val syncModule =
    module {

        // Storage utilities
        single {
            FileStorage(androidContext())
        }

        single {
            ThumbnailCacheMigration(
                context = androidContext(),
                fileStorage = get(),
            )
        }

        single {
            ChecksumValidator()
        }

        single {
            FileDownloader(api = get())
        }

        single {
            ThumbnailDownloader(
                fileDownloader = get(),
                fileStorage = get(),
            )
        }

        // Repository implementations
        single<ManifestDataSource> {
            ManifestRepositoryImpl(
                api = get(),
                dao = get(),
            )
        }

        single<RemoteDrawingDataSource> {
            RemoteDrawingRepositoryImpl(
                context = androidContext(),
                fileDownloader = get(),
                fileStorage = get(),
                checksumValidator = get(),
            )
        }

        // Sync Manager - Main orchestrator
        single<DrawingSyncManager> {
            DrawingSyncManagerImpl(
                manifestDataSource = get(),
                remoteDrawingDataSource = get(),
                localDrawingDataSource = get(),
                thumbnailDownloader = get(),
                fileStorage = get(),
                thumbnailCacheMigration = get(),
                remoteConfigRepository = get(),
                analytics = get(),
            )
        }
    }
