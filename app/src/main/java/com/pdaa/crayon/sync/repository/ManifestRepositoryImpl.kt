package com.pdaa.crayon.sync.repository

import com.pdaa.crayon.database.CrayonDAO
import com.pdaa.crayon.database.models.ManifestMetadataDB
import com.pdaa.crayon.domain.sync.data.ManifestDataSource
import com.pdaa.crayon.domain.sync.entity.DrawingManifest
import com.pdaa.crayon.network.api.CrayonBackendApi
import com.pdaa.crayon.network.mappers.toDomain

/**
 * Repository implementation for managing manifest data.
 * Handles fetching manifests from the backend and tracking version in the database.
 */
class ManifestRepositoryImpl(private val api: CrayonBackendApi, private val dao: CrayonDAO) : ManifestDataSource {
    override suspend fun fetchRemoteManifest(): DrawingManifest {
        val manifestDto = api.getManifest()
        return manifestDto.toDomain()
    }

    override suspend fun getCurrentManifestVersion(): Int {
        val metadata = dao.getManifestMetadata()
        return metadata?.currentVersion ?: 0
    }

    override suspend fun updateManifestVersion(version: Int) {
        val currentMetadata = dao.getManifestMetadata()
        val timestamp = System.currentTimeMillis()

        val updatedMetadata =
            if (currentMetadata != null) {
                currentMetadata.copy(
                    currentVersion = version,
                    lastSuccessfulSyncTimestamp = timestamp,
                    syncInProgress = false,
                )
            } else {
                ManifestMetadataDB(
                    id = 1,
                    currentVersion = version,
                    lastSyncTimestamp = timestamp,
                    lastSuccessfulSyncTimestamp = timestamp,
                    syncInProgress = false,
                )
            }

        dao.upsertManifestMetadata(updatedMetadata)
    }

    override suspend fun getLastSyncTimestamp(): Long? {
        val metadata = dao.getManifestMetadata()
        return metadata?.lastSuccessfulSyncTimestamp
    }

    override suspend fun updateLastSyncTimestamp(timestamp: Long) {
        val currentMetadata = dao.getManifestMetadata()

        val updatedMetadata =
            if (currentMetadata != null) {
                currentMetadata.copy(
                    lastSyncTimestamp = timestamp,
                    lastSuccessfulSyncTimestamp = timestamp,
                )
            } else {
                ManifestMetadataDB(
                    id = 1,
                    currentVersion = 0,
                    lastSyncTimestamp = timestamp,
                    lastSuccessfulSyncTimestamp = timestamp,
                    syncInProgress = false,
                )
            }

        dao.upsertManifestMetadata(updatedMetadata)
    }

    override suspend fun isSyncInProgress(): Boolean {
        val metadata = dao.getManifestMetadata()
        return metadata?.syncInProgress ?: false
    }

    override suspend fun setSyncInProgress(inProgress: Boolean) {
        val currentMetadata = dao.getManifestMetadata()
        val timestamp = System.currentTimeMillis()

        val updatedMetadata =
            if (currentMetadata != null) {
                currentMetadata.copy(
                    syncInProgress = inProgress,
                    lastSyncTimestamp = if (inProgress) timestamp else currentMetadata.lastSyncTimestamp,
                )
            } else {
                ManifestMetadataDB(
                    id = 1,
                    currentVersion = 0,
                    lastSyncTimestamp = timestamp,
                    lastSuccessfulSyncTimestamp = null,
                    syncInProgress = inProgress,
                )
            }

        dao.upsertManifestMetadata(updatedMetadata)
    }
}
