package com.pdaa.crayon.di

import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.pdaa.crayon.BuildConfig
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.common.forceupdate.ForceUpdateViewModel
import com.pdaa.crayon.remoteconfig.FirebaseRemoteConfigDataSourceImpl
import com.pdaa.crayon.remoteconfig.RemoteConfigDataSource
import com.pdaa.crayon.remoteconfig.RemoteConfigKeys
import com.pdaa.crayon.remoteconfig.RemoteConfigRepository
import com.pdaa.crayon.remoteconfig.RemoteConfigRepositoryImpl
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

private const val DEBUG_FETCH_INTERVAL_SECONDS = 0L
private const val RELEASE_FETCH_INTERVAL_SECONDS = 3_600L

val remoteConfigModule =
    module {

        single<FirebaseRemoteConfig> {
            Firebase.remoteConfig.apply {
                setConfigSettingsAsync(
                    remoteConfigSettings {
                        minimumFetchIntervalInSeconds =
                            if (BuildConfig.DEBUG) {
                                DEBUG_FETCH_INTERVAL_SECONDS
                            } else {
                                RELEASE_FETCH_INTERVAL_SECONDS
                            }
                    },
                )
                setDefaultsAsync(
                    mapOf(
                        RemoteConfigKeys.MIN_REQUIRED_VERSION_CODE to RemoteConfigKeys.DEFAULT_MIN_VERSION_CODE,
                        RemoteConfigKeys.MIN_MANIFEST_VERSION to RemoteConfigKeys.DEFAULT_MIN_MANIFEST_VERSION,
                    ),
                )
            }
        }

        single<RemoteConfigDataSource> { FirebaseRemoteConfigDataSourceImpl(get()) }
        single<RemoteConfigRepository> { RemoteConfigRepositoryImpl(get()) }

        viewModel {
            ForceUpdateViewModel(
                repository = get<RemoteConfigRepository>(),
                currentVersionCode = BuildConfig.VERSION_CODE.toLong(),
                analytics = get<AnalyticsManager>(),
            )
        }
    }
