package com.pdaa.crayon.database.repository

import com.pdaa.crayon.data.DrawingDownloadManager
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.domain.sync.data.RemoteDrawingDataSource
import com.pdaa.crayon.domain.sync.entity.Dimensions
import com.pdaa.crayon.domain.sync.entity.RemoteDrawing
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingDownloadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File

/**
 * Implementation of DrawingDownloadManager for managing remote SVG downloads.
 *
 * Responsibilities:
 * - Downloads SVG files using RemoteDrawingDataSource
 * - Updates Room database with local file paths
 * - Validates file existence and integrity
 * - Emits reactive state updates via StateFlow
 *
 * Thread safety:
 * - All database operations run on IO dispatcher
 * - StateFlow is thread-safe
 * - Concurrent downloads prevented by state check
 */
class DrawingDownloadManagerImpl(
    private val remoteDrawingDataSource: RemoteDrawingDataSource,
    private val drawingLocalDataSource: DrawingLocalDataSource
) : DrawingDownloadManager {

    private val _downloadState = MutableStateFlow<DrawingDownloadState>(
        DrawingDownloadState.Idle
    )
    override val downloadState: StateFlow<DrawingDownloadState> = _downloadState.asStateFlow()

    override suspend fun downloadDrawingSVG(drawing: Drawing) {
        // Validate preconditions
        require(!drawing.isLocal) {
            "Cannot download local drawings - they use R.drawable resources"
        }
        require(drawing.svgUrl != null) {
            "Drawing must have svgUrl for download (drawing.id=${drawing.id})"
        }

        // Check if already downloaded - if so, emit success immediately
        if (isDrawingDownloaded(drawing)) {
            Timber.d("DrawingDownloadManager: Drawing ${drawing.id} already downloaded, skipping")
            _downloadState.value = DrawingDownloadState.Success(drawing)
            return
        }

        // Check if already downloading
        if (_downloadState.value is DrawingDownloadState.Downloading) {
            Timber.w("DrawingDownloadManager: Download already in progress, ignoring request")
            return
        }

        _downloadState.value = DrawingDownloadState.Downloading(progress = 0)

        try {
            Timber.d("DrawingDownloadManager: Starting SVG download for ${drawing.id}")

            // Convert Drawing to RemoteDrawing for download API
            val remoteDrawing = RemoteDrawing(
                id = drawing.id,
                name = drawing.name,
                nameEn = drawing.nameEn,
                category = drawing.category,
                difficulty = drawing.difficulty,
                tags = drawing.tags,
                svgUrl = drawing.svgUrl!!,
                thumbnailUrl = drawing.thumbnailUrl ?: "",
                aspectRatio = drawing.aspectRatio,
                dimensions = Dimensions(drawing.width, drawing.height),
                fileSize = drawing.fileSize,
                premium = drawing.premium,
                addedDate = drawing.addedDate,
                checksum = drawing.checksum ?: ""
            )

            // Download SVG file (blocking I/O operation)
            _downloadState.value = DrawingDownloadState.Downloading(progress = 50)

            val svgPath = withContext(Dispatchers.IO) {
                remoteDrawingDataSource.downloadDrawingSVG(remoteDrawing)
            }

            Timber.d("DrawingDownloadManager: SVG downloaded to $svgPath")

            // Validate file exists
            val file = File(svgPath)
            if (!file.exists() || !file.isFile || file.length() == 0L) {
                throw IllegalStateException("Downloaded file is invalid: $svgPath")
            }

            // Update database with svgPath
            val updatedDrawing = drawing.copy(svgPath = svgPath)
            withContext(Dispatchers.IO) {
                drawingLocalDataSource.saveDrawing(updatedDrawing)
            }

            Timber.d("DrawingDownloadManager: Database updated with svgPath")

            _downloadState.value = DrawingDownloadState.Success(updatedDrawing)

        } catch (e: Exception) {
            Timber.e(e, "DrawingDownloadManager: Download failed for ${drawing.id}")

            // Determine emoji based on error type
            val emoji = when {
                e.message?.contains("network", ignoreCase = true) == true -> "📡"
                e.message?.contains("checksum", ignoreCase = true) == true -> "⚠️"
                else -> "😢"
            }

            _downloadState.value = DrawingDownloadState.Error(
                message = e.localizedMessage ?: "Download failed",
                emoji = emoji
            )
        }
    }

    override suspend fun isDrawingDownloaded(drawing: Drawing): Boolean {
        // Local drawings always "downloaded" (use R.drawable)
        if (drawing.isLocal) {
            Timber.d("DrawingDownloadManager: Local drawing ${drawing.id} - always available")
            return true
        }

        // Check if svgPath exists and file is valid
        val svgPath = drawing.svgPath
        if (svgPath == null) {
            Timber.d("DrawingDownloadManager: Drawing ${drawing.id} has no svgPath - not downloaded")
            return false
        }

        val file = File(svgPath)
        val isValid = file.exists() && file.isFile && file.length() > 0

        Timber.d(
            "DrawingDownloadManager: Drawing ${drawing.id} svgPath exists=$isValid (path=$svgPath)"
        )

        return isValid
    }

    override fun resetState() {
        Timber.d("DrawingDownloadManager: Resetting state to Idle")
        _downloadState.value = DrawingDownloadState.Idle
    }
}
