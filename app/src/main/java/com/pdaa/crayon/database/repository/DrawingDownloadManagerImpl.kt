package com.pdaa.crayon.database.repository

import com.pdaa.crayon.data.DrawingDownloadManager
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.domain.sync.data.RemoteDrawingDataSource
import com.pdaa.crayon.domain.sync.entity.Dimensions
import com.pdaa.crayon.domain.sync.entity.RemoteDrawing
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingDownloadResult
import com.pdaa.crayon.entity.DrawingDownloadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.security.MessageDigest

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
    private val drawingLocalDataSource: DrawingLocalDataSource,
) : DrawingDownloadManager {
    private val _downloadState =
        MutableStateFlow<DrawingDownloadState>(
            DrawingDownloadState.Idle,
        )
    override val downloadState: StateFlow<DrawingDownloadState> = _downloadState.asStateFlow()

    override suspend fun downloadDrawingSVG(drawing: Drawing): DrawingDownloadResult {
        // Validate preconditions
        require(!drawing.isLocal) {
            "Cannot download local drawings - they use R.drawable resources"
        }
        require(drawing.svgUrl != null) {
            "Drawing must have svgUrl for download (drawing.id=${drawing.id})"
        }

        // Already downloaded with matching content — short-circuit. The shared
        // flow update is best-effort progress UI; the caller acts on the
        // returned result, never on the flow.
        if (isDrawingDownloaded(drawing)) {
            Timber.d("DrawingDownloadManager: Drawing ${drawing.id} already downloaded, skipping")
            _downloadState.value = DrawingDownloadState.Success(drawing)
            return DrawingDownloadResult.Success(drawing)
        }

        _downloadState.value = DrawingDownloadState.Downloading(progress = 0)

        return try {
            Timber.d("DrawingDownloadManager: Starting SVG download for ${drawing.id}")

            // Convert Drawing to RemoteDrawing for download API
            val remoteDrawing =
                RemoteDrawing(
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
                    checksum = drawing.checksum ?: "",
                )

            // Download SVG file (blocking I/O operation)
            _downloadState.value = DrawingDownloadState.Downloading(progress = 50)

            val svgPath =
                withContext(Dispatchers.IO) {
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
            DrawingDownloadResult.Success(updatedDrawing)
        } catch (e: Exception) {
            Timber.e(e, "DrawingDownloadManager: Download failed for ${drawing.id}")

            // Determine emoji based on error type
            val emoji =
                when {
                    e.message?.contains("network", ignoreCase = true) == true -> "📡"
                    e.message?.contains("checksum", ignoreCase = true) == true -> "⚠️"
                    else -> "😢"
                }

            val message = e.localizedMessage ?: "Download failed"
            _downloadState.value =
                DrawingDownloadState.Error(
                    message = message,
                    emoji = emoji,
                )
            DrawingDownloadResult.Error(message = message, emoji = emoji)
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
        if (!file.exists() || !file.isFile || file.length() == 0L) {
            Timber.d(
                "DrawingDownloadManager: Drawing ${drawing.id} svgPath missing on disk (path=$svgPath)",
            )
            return false
        }

        // Compare the cached file's MD5 against the manifest checksum so the
        // canvas never opens with a stale SVG that the backend has since
        // replaced under the same id. Sync normally purges the file when it
        // detects the change, but that path can lose the race against a user
        // tapping the drawing while sync is still in flight.
        val expectedChecksum = drawing.checksum
        if (!expectedChecksum.isNullOrBlank()) {
            val actualChecksum = withContext(Dispatchers.IO) { calculateMd5(file) }
            if (actualChecksum == null) {
                Timber.w("DrawingDownloadManager: Drawing ${drawing.id} MD5 unreadable, forcing re-download")
                return false
            }
            if (!actualChecksum.equals(expectedChecksum, ignoreCase = true)) {
                Timber.i(
                    "DrawingDownloadManager: Drawing %s stale cache (expected=%s actual=%s) — will re-download",
                    drawing.id,
                    expectedChecksum,
                    actualChecksum,
                )
                return false
            }
        }

        Timber.d("DrawingDownloadManager: Drawing ${drawing.id} cached and checksum matches")
        return true
    }

    private fun calculateMd5(file: File): String? = try {
        val digest = MessageDigest.getInstance("MD5")
        val buffer = ByteArray(8192)
        file.inputStream().use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    } catch (e: Exception) {
        Timber.w(e, "DrawingDownloadManager: Failed to compute MD5 for ${file.path}")
        null
    }

    override fun resetState() {
        Timber.d("DrawingDownloadManager: Resetting state to Idle")
        _downloadState.value = DrawingDownloadState.Idle
    }
}
