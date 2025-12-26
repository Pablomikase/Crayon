package com.pdaa.crayon.entity

/**
 * Represents the state of a remote drawing SVG download operation.
 *
 * Used by DrawingDownloadManager to communicate download progress
 * to UI components (DrawingLoadingScreen).
 *
 * States are mutually exclusive - a download can only be in one state at a time.
 */
sealed class DrawingDownloadState {
    /**
     * Initial state - no download in progress.
     * Returned after resetState() is called.
     */
    data object Idle : DrawingDownloadState()

    /**
     * Download is in progress.
     *
     * @param progress Download progress percentage (0-100)
     */
    data class Downloading(
        val progress: Int = 0
    ) : DrawingDownloadState()

    /**
     * Download completed successfully.
     *
     * @param drawing Updated drawing with svgPath populated
     */
    data class Success(
        val drawing: Drawing
    ) : DrawingDownloadState()

    /**
     * Download failed with an error.
     *
     * @param message Error description (for logging/debugging)
     * @param emoji Kid-friendly emoji for error feedback (default: 😢)
     */
    data class Error(
        val message: String,
        val emoji: String = "😢"
    ) : DrawingDownloadState()
}
