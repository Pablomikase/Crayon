package com.pdaa.crayon.remoteconfig

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import kotlinx.coroutines.tasks.await
import timber.log.Timber

class FirebaseRemoteConfigDataSourceImpl(
    private val remoteConfig: FirebaseRemoteConfig,
) : RemoteConfigDataSource {

    override suspend fun fetchAndActivate(): Boolean = try {
        remoteConfig.fetchAndActivate().await()
    } catch (e: Exception) {
        Timber.w(e, "RemoteConfig fetchAndActivate failed (likely offline)")
        false
    }

    override fun getLong(key: String): Long = remoteConfig.getLong(key)
}
