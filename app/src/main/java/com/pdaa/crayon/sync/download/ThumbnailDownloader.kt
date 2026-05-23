package com.pdaa.crayon.sync.download

import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.sync.storage.FileStorage
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeout
import timber.log.Timber
import java.io.File
import java.security.MessageDigest

/**
 * Downloads thumbnails for remote drawings during sync.
 * Updates Drawing entities with local thumbnailPath.
 */
class ThumbnailDownloader(private val fileDownloader: FileDownloader, private val fileStorage: FileStorage) {
    companion object {
        private const val TIMEOUT_PER_THUMBNAIL_MS = 10_000L // 10 seconds
    }

    /**
     * Result of thumbnail download operation.
     */
    sealed class ThumbnailDownloadResult {
        data class Success(val drawing: Drawing) : ThumbnailDownloadResult()

        data class Failure(val drawing: Drawing, val error: String) : ThumbnailDownloadResult()
    }

    /**
     * Downloads thumbnails for all provided drawings in parallel.
     * Only downloads for remote drawings with non-null thumbnailUrl.
     * Skips drawings that already have thumbnails cached.
     *
     * @param drawings List of Drawing entities (may include local drawings)
     * @return List of Drawing entities with updated thumbnailPath (successful downloads)
     */
    suspend fun downloadThumbnails(drawings: List<Drawing>): List<Drawing> = coroutineScope {
        Timber.d("ThumbnailDownloader: Starting download for ${drawings.size} drawings")

        // Filter: only remote drawings with thumbnailUrl that don't already have local thumbnailPath
        val drawingsToDownload =
            drawings.filter { drawing ->
                !drawing.isLocal &&
                    drawing.thumbnailUrl != null &&
                    drawing.thumbnailPath == null
            }

        Timber.d("ThumbnailDownloader: ${drawingsToDownload.size} thumbnails need downloading")

        if (drawingsToDownload.isEmpty()) {
            Timber.d("ThumbnailDownloader: No thumbnails to download, returning original list")
            return@coroutineScope drawings
        }

        // Download all thumbnails in parallel
        val downloadResults =
            drawingsToDownload
                .map { drawing ->
                    async {
                        downloadSingleThumbnail(drawing)
                    }
                }.awaitAll()

        // Log results
        val successCount = downloadResults.count { it is ThumbnailDownloadResult.Success }
        val failureCount = downloadResults.count { it is ThumbnailDownloadResult.Failure }
        Timber.i(
            "ThumbnailDownloader: Completed $successCount/${drawingsToDownload.size} downloads ($failureCount failures)",
        )

        // Create map of drawing ID to updated Drawing
        val updatedDrawingsMap =
            downloadResults
                .filterIsInstance<ThumbnailDownloadResult.Success>()
                .associate { it.drawing.id to it.drawing }

        // Return updated list: Replace successful downloads, keep original for failures/local
        drawings.map { original ->
            updatedDrawingsMap[original.id] ?: original
        }
    }

    /**
     * Downloads thumbnail for a single drawing with timeout.
     * Returns original drawing on failure (keeps remote thumbnailUrl).
     */
    private suspend fun downloadSingleThumbnail(drawing: Drawing): ThumbnailDownloadResult {
        return try {
            val thumbnailUrl =
                drawing.thumbnailUrl
                    ?: return ThumbnailDownloadResult.Failure(drawing, "No thumbnailUrl")

            // Check if already cached (safety check)
            if (fileStorage.thumbnailExists(drawing.id, drawing.category)) {
                val existingFile = fileStorage.getThumbnailFile(drawing.id, drawing.category)
                Timber.d("ThumbnailDownloader: Thumbnail already cached for ${drawing.id}")
                return ThumbnailDownloadResult.Success(
                    drawing.copy(thumbnailPath = existingFile.absolutePath),
                )
            }

            // Download with timeout
            val downloadResult =
                withTimeout(TIMEOUT_PER_THUMBNAIL_MS) {
                    val destinationFile = fileStorage.getThumbnailFile(drawing.id, drawing.category)
                    fileDownloader.downloadThumbnail(thumbnailUrl, destinationFile)
                }

            when (downloadResult) {
                is FileDownloader.DownloadResult.Success -> {
                    Timber.d(
                        "ThumbnailDownloader: Downloaded thumbnail for %s (%d bytes, md5=%s)",
                        drawing.id,
                        downloadResult.bytesDownloaded,
                        md5OfFile(downloadResult.file),
                    )
                    ThumbnailDownloadResult.Success(
                        drawing.copy(thumbnailPath = downloadResult.file.absolutePath),
                    )
                }
                is FileDownloader.DownloadResult.Failure -> {
                    Timber.w(
                        "ThumbnailDownloader: Failed to download thumbnail for ${drawing.id}: ${downloadResult.error}",
                    )
                    ThumbnailDownloadResult.Failure(drawing, downloadResult.error)
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "ThumbnailDownloader: Exception downloading thumbnail for ${drawing.id}")
            ThumbnailDownloadResult.Failure(drawing, e.message ?: "Unknown error")
        }
    }

    /**
     * Computes the MD5 of the just-downloaded thumbnail so we can correlate
     * "I see the old image" bug reports against the actual bytes the client
     * received. Cheap on small thumbnail files; kept defensive so a logging
     * failure never fails the sync.
     */
    private fun md5OfFile(file: File): String = try {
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
        "md5-error:${e.message}"
    }
}
