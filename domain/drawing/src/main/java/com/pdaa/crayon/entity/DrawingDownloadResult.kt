package com.pdaa.crayon.entity

/**
 * Result of a [com.pdaa.crayon.data.DrawingDownloadManager.downloadDrawingSVG] call.
 *
 * Returned directly to the caller so each download flow only acts on its own
 * outcome. The shared progress [DrawingDownloadState] flow remains available
 * for UI affordances (spinner / error emoji) but is no longer the source of
 * truth for navigation — it was leaking the previous drawing's Success to the
 * next loading screen when two requests overlapped.
 */
sealed class DrawingDownloadResult {
    data class Success(val drawing: Drawing) : DrawingDownloadResult()

    data class Error(val message: String, val emoji: String = "😢") : DrawingDownloadResult()
}
