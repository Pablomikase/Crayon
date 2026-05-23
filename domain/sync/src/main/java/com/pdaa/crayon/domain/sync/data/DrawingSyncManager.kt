package com.pdaa.crayon.domain.sync.data

import com.pdaa.crayon.domain.sync.entity.SyncResult
import com.pdaa.crayon.domain.sync.entity.SyncStatus
import com.pdaa.crayon.domain.sync.entity.UpdateCheckResult
import kotlinx.coroutines.flow.Flow

interface DrawingSyncManager {
    suspend fun syncDrawings(forceSync: Boolean = false): SyncResult

    suspend fun checkForUpdates(): UpdateCheckResult

    fun observeSyncStatus(): Flow<SyncStatus>

    suspend fun hasSyncedToday(): Boolean
}
