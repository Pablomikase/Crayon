package com.pdaa.crayon.sync.repository

import android.content.Context
import com.pdaa.crayon.domain.sync.data.RemoteDrawingDataSource
import com.pdaa.crayon.domain.sync.entity.RemoteDrawing
import com.pdaa.crayon.sync.download.FileDownloader
import com.pdaa.crayon.sync.storage.FileStorage
import com.pdaa.crayon.sync.validation.ChecksumValidator
import timber.log.Timber

/**
 * Repository implementation for managing remote drawing downloads.
 * Handles downloading SVGs and thumbnails, verifying checksums, and managing local storage.
 */
class RemoteDrawingRepositoryImpl(
    private val context: Context,
    private val fileDownloader: FileDownloader,
    private val fileStorage: FileStorage,
    private val checksumValidator: ChecksumValidator,
) : RemoteDrawingDataSource {
    override suspend fun getRemoteDrawings(): List<RemoteDrawing> {
        // This would typically fetch from a repository or database
        // For now, return empty - DrawingSyncManager will get drawings from manifest
        return emptyList()
    }

    override suspend fun downloadDrawingSVG(drawing: RemoteDrawing): String {
        val svgFile = fileStorage.getDrawingFile(drawing.id, drawing.category)

        val downloadResult = fileDownloader.downloadDrawing(drawing.svgUrl, svgFile)

        return when (downloadResult) {
            is FileDownloader.DownloadResult.Success -> {
                // Verify checksum
                val validationResult = checksumValidator.validateFile(svgFile, drawing.checksum)

                when (validationResult) {
                    is ChecksumValidator.ValidationResult.Valid -> {
                        svgFile.absolutePath
                    }
                    is ChecksumValidator.ValidationResult.Invalid -> {
                        Timber.e(
                            "Checksum mismatch for %s — expected=%s actual=%s sizeBytes=%d url=%s",
                            drawing.id,
                            validationResult.expected,
                            validationResult.actual,
                            downloadResult.bytesDownloaded,
                            drawing.svgUrl,
                        )
                        fileStorage.deleteDrawingSvg(drawing.id, drawing.category)
                        throw Exception(
                            "Checksum validation failed for ${drawing.id} " +
                                "(expected=${validationResult.expected} actual=${validationResult.actual})",
                        )
                    }
                    is ChecksumValidator.ValidationResult.Error -> {
                        Timber.e(
                            validationResult.exception,
                            "Checksum validation error for %s: %s",
                            drawing.id,
                            validationResult.message,
                        )
                        fileStorage.deleteDrawingSvg(drawing.id, drawing.category)
                        throw Exception("Checksum validation error for ${drawing.id}: ${validationResult.message}")
                    }
                }
            }
            is FileDownloader.DownloadResult.Failure -> {
                throw Exception(downloadResult.error)
            }
        }
    }

    override suspend fun downloadThumbnail(drawing: RemoteDrawing): String {
        val thumbnailFile = fileStorage.getThumbnailFile(drawing.id, drawing.category)

        val downloadResult = fileDownloader.downloadThumbnail(drawing.thumbnailUrl, thumbnailFile)

        return when (downloadResult) {
            is FileDownloader.DownloadResult.Success -> {
                thumbnailFile.absolutePath
            }
            is FileDownloader.DownloadResult.Failure -> {
                throw Exception(downloadResult.error)
            }
        }
    }

    override suspend fun verifyChecksum(filePath: String, expectedChecksum: String): Boolean {
        val file = java.io.File(filePath)
        val validationResult = checksumValidator.validateFile(file, expectedChecksum)
        return validationResult is ChecksumValidator.ValidationResult.Valid
    }

    override suspend fun deleteDrawingFiles(drawing: RemoteDrawing) {
        fileStorage.deleteDrawing(drawing.id, drawing.category)
    }
}
