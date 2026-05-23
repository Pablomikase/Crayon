package com.pdaa.crayon.data

import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingDownloadResult
import com.pdaa.crayon.entity.DrawingDownloadState
import kotlinx.coroutines.flow.StateFlow

/**
 * Manager for downloading remote drawing SVG files on-demand.
 *
 * Responsibilities:
 * - Download SVG files from remote URLs
 * - Update local database with downloaded file paths
 * - Validate file existence and integrity
 * - Emit download state updates for UI
 *
 * Implementation lives in app/data layer (DrawingDownloadManagerImpl).
 * Interface defined here in domain layer for Clean Architecture.
 */
interface DrawingDownloadManager {
    /**
     * Observes the current download state.
     *
     * UI components (DrawingLoadingScreen) subscribe to this for real-time updates.
     * States: Idle, Downloading(progress), Success(drawing), Error(message, emoji)
     */
    val downloadState: StateFlow<DrawingDownloadState>

    /**
     * Downloads SVG file for a remote drawing and updates database.
     *
     * Process:
     * 1. Emits Downloading state with progress updates
     * 2. Downloads SVG from drawing.svgUrl to local file storage
     * 3. Validates checksum (if available)
     * 4. Updates drawing.svgPath in Room database
     * 5. Returns Success with the updated drawing, or Error on failure
     *
     * The return value is the source of truth for the caller: the shared
     * [downloadState] flow is only kept for progress UI and may reflect other
     * concurrent transitions, so per-screen navigation must use the result
     * instead.
     *
     * @param drawing Remote drawing to download (must have svgUrl)
     * @throws IllegalArgumentException if drawing.svgUrl is null or drawing is local
     */
    suspend fun downloadDrawingSVG(drawing: Drawing): DrawingDownloadResult

    /**
     * Checks if a drawing's SVG file is already downloaded locally.
     *
     * Validation:
     * - Local drawings: Always returns true (use R.drawable)
     * - Remote drawings: Checks if svgPath exists and file is valid
     *
     * @param drawing Drawing to check
     * @return true if SVG is available locally, false otherwise
     */
    suspend fun isDrawingDownloaded(drawing: Drawing): Boolean

    /**
     * Resets download state to Idle.
     *
     * Call this when:
     * - Navigating away from loading screen
     * - Cleaning up after successful download
     * - Preparing for a new download
     */
    fun resetState()
}
