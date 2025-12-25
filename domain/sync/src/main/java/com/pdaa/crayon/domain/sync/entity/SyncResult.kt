package com.pdaa.crayon.domain.sync.entity

data class SyncResult(
    val success: Boolean,
    val newDrawingsCount: Int,
    val updatedDrawingsCount: Int,
    val failedDrawingsCount: Int,
    val error: String? = null
)

data class UpdateCheckResult(
    val updatesAvailable: Boolean,
    val currentVersion: Int,
    val latestVersion: Int
)
