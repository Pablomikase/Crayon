package com.pdaa.crayon.data

/**
 * Lightweight projection of a remote drawing row, scoped to the fields sync
 * actually needs. Returned by DrawingLocalDataSource.getRemoteDrawingChecksums
 * so sync can both diff checksums (cache invalidation) and resolve the
 * category of orphan ids (file cleanup) without fetching the full Drawing.
 */
data class RemoteDrawingChecksum(
    val checksum: String?,
    val category: String
)
