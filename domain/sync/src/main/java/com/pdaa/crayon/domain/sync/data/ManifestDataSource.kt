package com.pdaa.crayon.domain.sync.data

import com.pdaa.crayon.domain.sync.entity.DrawingManifest

interface ManifestDataSource {
    suspend fun fetchRemoteManifest(): DrawingManifest

    suspend fun getCurrentManifestVersion(): Int

    suspend fun updateManifestVersion(version: Int)

    suspend fun getLastSyncTimestamp(): Long?

    suspend fun updateLastSyncTimestamp(timestamp: Long)

    suspend fun isSyncInProgress(): Boolean

    suspend fun setSyncInProgress(inProgress: Boolean)
}
