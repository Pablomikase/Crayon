package com.pdaa.crayon.domain.sync.data

import com.pdaa.crayon.domain.sync.entity.RemoteDrawing

interface RemoteDrawingDataSource {
    suspend fun getRemoteDrawings(): List<RemoteDrawing>

    suspend fun downloadDrawingSVG(drawing: RemoteDrawing): String // Returns local path

    suspend fun downloadThumbnail(drawing: RemoteDrawing): String // Returns local path

    suspend fun verifyChecksum(filePath: String, expectedChecksum: String): Boolean

    suspend fun deleteDrawingFiles(drawing: RemoteDrawing)
}
