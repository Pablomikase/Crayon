package com.pdaa.crayon.database.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "manifest_metadata")
data class ManifestMetadataDB(
    @PrimaryKey
    val id: Int = 1,                           // Always 1 (single row table)
    val currentVersion: Int = 0,               // Current manifest version
    val lastSyncTimestamp: Long = 0L,          // Last sync attempt timestamp
    val lastSuccessfulSyncTimestamp: Long? = null,  // Last successful sync
    val syncInProgress: Boolean = false        // Is sync currently running
)
