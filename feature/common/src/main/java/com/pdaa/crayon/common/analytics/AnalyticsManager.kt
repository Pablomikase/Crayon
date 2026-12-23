package com.pdaa.crayon.common.analytics

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.pdaa.crayon.ui.common.BuildConfig
import timber.log.Timber

/**
 * Analytics service for Firebase Analytics integration.
 * Provides type-safe event logging methods with automatic debug logging.
 *
 * All events are logged to Firebase Analytics in production.
 * In DEBUG builds, events are also logged to Logcat via Timber.
 *
 * Note: Required permissions (INTERNET, ACCESS_NETWORK_STATE, WAKE_LOCK) are declared
 * in the app module's AndroidManifest.xml
 */
class AnalyticsManager(context: Context) {
    @SuppressLint("MissingPermission")
    private val analytics = FirebaseAnalytics.getInstance(context)

    // =========================================================================
    // PARAMETER KEYS (Constants)
    // =========================================================================

    companion object {
        // Common parameters
        private const val KEY_TIMESTAMP = "timestamp"

        // Drawing/Painting parameters
        private const val KEY_DRAWING_NAME = "drawing_name"
        private const val KEY_DRAWING_ID = "drawing_id"
        private const val KEY_PAINTING_ID = "painting_id"

        // Category parameters
        private const val KEY_CATEGORY_NAME = "category_name"
        private const val KEY_DRAWING_COUNT = "drawing_count"
        private const val KEY_PAINTING_COUNT = "painting_count"
        private const val KEY_TOTAL_PAINTINGS = "total_paintings"

        // Source parameters
        private const val KEY_SOURCE = "source"
        private const val KEY_SCREEN_CONTEXT = "screen_context"

        // Tool parameters
        private const val KEY_TOOL_NAME = "tool_name"
        private const val KEY_COLOR_VALUE = "color_value"
        private const val KEY_PALETTE_NAME = "palette_name"
        private const val KEY_POSITION = "position"
        private const val KEY_IS_EXPANDED = "is_expanded"

        // Session parameters
        private const val KEY_SESSION_DURATION_MS = "session_duration_ms"
        private const val KEY_STROKE_COUNT = "stroke_count"

        // Sync parameters
        private const val KEY_TRIGGER_TYPE = "trigger_type"
        private const val KEY_DURATION_MS = "duration_ms"
        private const val KEY_DRAWINGS_COUNT = "drawings_count"

        // Error parameters
        private const val KEY_ERROR_MESSAGE = "error_message"

        // Save parameters
        private const val KEY_SAVE_DURATION_MS = "save_duration_ms"

        // Notification permission parameters
        private const val KEY_TRIGGER = "trigger"
        private const val KEY_SAVE_COUNT = "save_count"

        // Force update parameters
        private const val KEY_CURRENT_VERSION_CODE = "current_version_code"
        private const val KEY_MIN_REQUIRED_VERSION_CODE = "min_required_version_code"
    }

    // =========================================================================
    // HOME SCREEN EVENTS (7 events)
    // =========================================================================

    fun logHomeScreenOpened() {
        logEvent("home_screen_opened") {
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logRecentPaintingTapped(paintingId: String, drawingName: String) {
        logEvent("recent_painting_tapped") {
            param(KEY_PAINTING_ID, paintingId)
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logNewDrawingExplored(drawingName: String, drawingId: String) {
        logEvent("new_drawing_explored") {
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_DRAWING_ID, drawingId)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logSuggestedDrawingSelected(drawingName: String, drawingId: String) {
        logEvent("suggested_drawing_selected") {
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_DRAWING_ID, drawingId)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logSyncTriggered(triggerType: String) {
        logEvent("sync_triggered") {
            param(KEY_TRIGGER_TYPE, triggerType)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logSyncCompleted(durationMs: Long, drawingsCount: Int) {
        logEvent("sync_completed") {
            param(KEY_DURATION_MS, durationMs)
            param(KEY_DRAWINGS_COUNT, drawingsCount)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logSyncFailed(errorMessage: String) {
        logEvent("sync_failed") {
            param(KEY_ERROR_MESSAGE, errorMessage)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    // =========================================================================
    // DRAWING CATALOG EVENTS (7 events)
    // =========================================================================

    fun logDrawingsCatalogOpened() {
        logEvent("drawings_catalog_opened") {
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logDrawingCategoryExpanded(categoryName: String, drawingCount: Int) {
        logEvent("drawing_category_expanded") {
            param(KEY_CATEGORY_NAME, categoryName)
            param(KEY_DRAWING_COUNT, drawingCount)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logDrawingCategoryCollapsed(categoryName: String) {
        logEvent("drawing_category_collapsed") {
            param(KEY_CATEGORY_NAME, categoryName)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logDrawingCategoryFilterAdded(categoryId: String) {
        logEvent("drawing_category_filter_added") {
            param("category_id", categoryId)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logDrawingCategoryFilterRemoved(categoryId: String) {
        logEvent("drawing_category_filter_removed") {
            param("category_id", categoryId)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logDrawingSelected(drawingName: String, drawingId: String, source: String, screenContext: String) {
        logEvent("drawing_selected") {
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_DRAWING_ID, drawingId)
            param(KEY_SOURCE, source)
            param(KEY_SCREEN_CONTEXT, screenContext)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logRemoteDrawingDownloadStarted(drawingName: String, drawingId: String) {
        logEvent("remote_drawing_download_started") {
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_DRAWING_ID, drawingId)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logRemoteDrawingDownloadCompleted(drawingName: String, durationMs: Long) {
        logEvent("remote_drawing_download_completed") {
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_DURATION_MS, durationMs)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logRemoteDrawingDownloadFailed(drawingName: String, errorMessage: String) {
        logEvent("remote_drawing_download_failed") {
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_ERROR_MESSAGE, errorMessage)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    /**
     * Logs when user taps FAB without selecting a drawing first
     */
    fun logFabPressedWithoutDrawingSelected() {
        logEvent("fab_pressed_without_drawing") {
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    // =========================================================================
    // CANVAS/EDITOR EVENTS (12 events)
    // =========================================================================

    fun logCanvasScreenOpened(drawingName: String, drawingId: String) {
        logEvent("canvas_screen_opened") {
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_DRAWING_ID, drawingId)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logToolSelected(toolName: String) {
        logEvent("tool_selected") {
            param(KEY_TOOL_NAME, toolName)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logColorPaletteToggled(paletteName: String, isExpanded: Boolean) {
        logEvent("color_palette_toggled") {
            param(KEY_PALETTE_NAME, paletteName)
            param(KEY_IS_EXPANDED, isExpanded)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logColorSelected(colorValue: String, paletteName: String) {
        logEvent("color_selected") {
            param(KEY_COLOR_VALUE, colorValue)
            param(KEY_PALETTE_NAME, paletteName)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    /**
     * @param sliderPosition Thickness slider position from 0 (thinnest) to 1 (thickest).
     *   Device independent, unlike the previous `thickness` pixel parameter it replaces.
     */
    fun logBrushThicknessChanged(sliderPosition: Float) {
        logEvent("brush_thickness_changed") {
            param(KEY_POSITION, sliderPosition.toDouble())
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logUndoPressed() {
        logEvent("undo_pressed") {
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logRedoPressed() {
        logEvent("redo_pressed") {
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logPaintingSaved(drawingName: String, saveDurationMs: Long, strokeCount: Int) {
        logEvent("painting_saved") {
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_SAVE_DURATION_MS, saveDurationMs)
            param(KEY_STROKE_COUNT, strokeCount)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logPaintingSaveError(errorMessage: String, drawingName: String) {
        logEvent("painting_save_error") {
            param(KEY_ERROR_MESSAGE, errorMessage)
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logCanvasScreenClosed(drawingName: String, sessionDurationMs: Long, strokesCount: Int) {
        logEvent("canvas_screen_closed") {
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_SESSION_DURATION_MS, sessionDurationMs)
            param(KEY_STROKE_COUNT, strokesCount)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logEraserToggled(isEnabled: Boolean) {
        logEvent("eraser_toggled") {
            param("is_enabled", isEnabled)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logMirrorToggled(isEnabled: Boolean) {
        logEvent("mirror_toggled") {
            param("is_enabled", isEnabled)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    // Note: logBrushIndicatorToggled removed - not in current EditorEvent structure

    // =========================================================================
    // PLAY MODE HERO EVENTS (2 events)
    // =========================================================================

    fun logPlayModeSelected(modeId: String) {
        logEvent("play_mode_selected") {
            param("mode_id", modeId)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logPlayModeUnavailableTapped(modeId: String) {
        logEvent("play_mode_unavailable_tapped") {
            param("mode_id", modeId)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    // =========================================================================
    // BLANK CANVAS / FREE DRAWING MODE EVENTS (3 events)
    // =========================================================================

    fun logBlankCanvasOpened() {
        logEvent("blank_canvas_opened") {
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logBlankCanvasSaved(strokeCount: Int, saveDurationMs: Long) {
        logEvent("blank_canvas_saved") {
            param(KEY_STROKE_COUNT, strokeCount)
            param(KEY_SAVE_DURATION_MS, saveDurationMs)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logBlankCanvasClosed(sessionDurationMs: Long, strokesCount: Int) {
        logEvent("blank_canvas_closed") {
            param(KEY_SESSION_DURATION_MS, sessionDurationMs)
            param(KEY_STROKE_COUNT, strokesCount)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    // =========================================================================
    // PAINTINGS GALLERY EVENTS (4 events)
    // =========================================================================

    fun logPaintingsGalleryOpened(totalPaintings: Int) {
        logEvent("paintings_gallery_opened") {
            param(KEY_TOTAL_PAINTINGS, totalPaintings)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logPaintingCategoryExpanded(categoryName: String, paintingCount: Int) {
        logEvent("painting_category_expanded") {
            param(KEY_CATEGORY_NAME, categoryName)
            param(KEY_PAINTING_COUNT, paintingCount)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logPaintingCategoryCollapsed(categoryName: String) {
        logEvent("painting_category_collapsed") {
            param(KEY_CATEGORY_NAME, categoryName)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logPaintingSelectedForDetail(paintingId: String, drawingName: String) {
        logEvent("painting_selected_for_detail") {
            param(KEY_PAINTING_ID, paintingId)
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    // =========================================================================
    // PAINTING DETAIL EVENTS (4 events)
    // =========================================================================

    fun logPaintingDetailOpened(paintingId: String, drawingName: String) {
        logEvent("painting_detail_opened") {
            param(KEY_PAINTING_ID, paintingId)
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logDeletePaintingRequested(paintingId: String) {
        logEvent("delete_painting_requested") {
            param(KEY_PAINTING_ID, paintingId)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logPaintingDeleted(paintingId: String, drawingName: String) {
        logEvent("painting_deleted") {
            param(KEY_PAINTING_ID, paintingId)
            param(KEY_DRAWING_NAME, drawingName)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logPaintingDeleteError(errorMessage: String, paintingId: String) {
        logEvent("painting_delete_error") {
            param(KEY_ERROR_MESSAGE, errorMessage)
            param(KEY_PAINTING_ID, paintingId)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    // =========================================================================
    // NOTIFICATION PERMISSION EVENTS
    // =========================================================================

    /**
     * Logs when the notification permission dialog is shown.
     * @param trigger "first_launch" or "save_reminder"
     * @param saveCount The current save count when dialog is shown
     */
    fun logNotificationPermissionShown(trigger: String, saveCount: Int) {
        logEvent("notification_permission_shown") {
            param(KEY_TRIGGER, trigger)
            param(KEY_SAVE_COUNT, saveCount)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    // =========================================================================
    // FORCE UPDATE EVENTS
    // =========================================================================

    fun logForceUpdateShown(currentVersionCode: Long, minRequiredVersionCode: Long) {
        logEvent("force_update_shown") {
            param(KEY_CURRENT_VERSION_CODE, currentVersionCode)
            param(KEY_MIN_REQUIRED_VERSION_CODE, minRequiredVersionCode)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logForceUpdateClicked() {
        logEvent("force_update_clicked") {
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    // =========================================================================
    // PARENTS MODE EVENTS
    // =========================================================================

    fun logParentsTabSelected() {
        logEvent("parents_tab_selected") {
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logParentGateShown() {
        logEvent("parent_gate_shown") {
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logParentGatePassed(attempts: Int) {
        logEvent("parent_gate_passed") {
            param("attempts", attempts)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logParentGateFailed() {
        logEvent("parent_gate_failed") {
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    fun logParentsSummaryViewed(totalPaintings: Int, drawingsUsed: Int) {
        logEvent("parents_summary_viewed") {
            param(KEY_TOTAL_PAINTINGS, totalPaintings)
            param("drawings_used", drawingsUsed)
            param(KEY_TIMESTAMP, System.currentTimeMillis())
        }
    }

    // =========================================================================
    // INTERNAL HELPER
    // =========================================================================

    private fun logEvent(eventName: String, params: Bundle.() -> Unit) {
        val bundle = Bundle().apply(params)
        analytics.logEvent(eventName, bundle)

        if (BuildConfig.DEBUG) {
            Timber.tag("Analytics").d("$eventName - ${bundle.toReadableString()}")
        }
    }

    private fun Bundle.toReadableString(): String {
        val pairs =
            keySet().map { key ->
                val value = get(key)
                "$key=$value"
            }
        return pairs.joinToString(", ", prefix = "{", postfix = "}")
    }
}

// Bundle extension functions for type-safe parameters
private fun Bundle.param(key: String, value: String) = putString(key, value)

private fun Bundle.param(key: String, value: Long) = putLong(key, value)

private fun Bundle.param(key: String, value: Int) = putInt(key, value)

private fun Bundle.param(key: String, value: Double) = putDouble(key, value)

private fun Bundle.param(key: String, value: Boolean) = putBoolean(key, value)
