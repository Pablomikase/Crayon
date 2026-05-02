package com.pdaa.crayon.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.domain.sync.data.DrawingSyncManager
import com.pdaa.crayon.domain.sync.entity.SyncStatus
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.entity.PaintingUI
import com.pdaa.crayon.common.analytics.AnalyticsManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * ViewModel for the Home screen.
 * Manages recent paintings, new drawings, suggested drawings, and on-demand sync.
 */
class HomeViewModel(
    private val paintingDataSource: PaintingDataSource,
    private val drawingDataSource: DrawingLocalDataSource,
    private val syncManager: DrawingSyncManager,
    private val analyticsManager: AnalyticsManager
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        observeSyncStatus()
        val syncJob = triggerDailySyncIfNeeded()
        viewModelScope.launch {
            // Wait for the daily sync to finish before observing data so the
            // home Flow emits once with the synced content instead of twice
            // (empty DB then post-sync). The timeout guard prevents the UI
            // from being blocked if the network hangs; the sync coroutine
            // keeps running in viewModelScope and its eventual write will
            // still update the UI without re-triggering the entry animation.
            withTimeoutOrNull(SYNC_GUARD_MS) { syncJob.join() }
            loadHomeData()
            loadCategories()
        }
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            combine(
                paintingDataSource.getAllPaintings(),
                drawingDataSource.getAllDrawings()
            ) { paintings, drawings ->
                Pair(paintings, drawings)
            }
                .catch { error ->
                    _state.value = _state.value.copy(
                        error = error.message ?: "Failed to load data",
                        isLoading = false
                    )
                }
                .collect { (paintings, drawings) ->
                    _state.value = _state.value.copy(
                        recentPaintings = paintings.take(5),
                        newDrawings = getNewDrawings(drawings),
                        suggestedDrawings = getSuggestedDrawings(drawings),
                        allDrawings = drawings,
                        isLoading = false,
                        error = null
                    )
                }
        }
    }

    private fun observeSyncStatus() {
        viewModelScope.launch {
            syncManager.observeSyncStatus()
                .collect { status ->
                    _state.value = _state.value.copy(syncStatus = status)
                }
        }
    }

    /**
     * Triggers daily sync validation.
     * Executes sync if it hasn't been performed today.
     * Shows loading state while syncing.
     */
    private fun triggerDailySyncIfNeeded(): Job {
        return viewModelScope.launch {
            try {
                // Check if we've already synced today
                val hasSyncedToday = syncManager.hasSyncedToday()

                if (!hasSyncedToday) {
                    // Keep loading state true while syncing
                    _state.value = _state.value.copy(isLoading = true)

                    // Track sync triggered
                    analyticsManager.logSyncTriggered(triggerType = "auto")
                    val syncStartTime = System.currentTimeMillis()

                    // Trigger sync with force to ensure it runs
                    val result = syncManager.syncDrawings(forceSync = true)

                    // Track result
                    if (result.success) {
                        val duration = System.currentTimeMillis() - syncStartTime
                        val totalDrawings = result.newDrawingsCount + result.updatedDrawingsCount
                        analyticsManager.logSyncCompleted(duration, totalDrawings)
                    } else {
                        analyticsManager.logSyncFailed(result.error ?: "Auto sync failed")
                    }

                    // Loading state will be set to false when loadHomeData completes
                }
            } catch (e: Exception) {
                // Track exception
                analyticsManager.logSyncFailed(e.message ?: "Exception during auto sync")
                // Silent failure - sync is optional, don't block home screen
                // Continue with loading home data
            }
        }
    }

    /**
     * Gets recently synced remote drawings (not local drawings).
     * Returns up to 10 most recent remote drawings.
     */
    private fun getNewDrawings(allDrawings: List<DrawingUI>): List<DrawingUI> {
        return allDrawings
            .filter { !it.isLocal } // Only remote drawings
            .sortedByDescending { it.addedDate }
            .take(10)
    }

    /**
     * Gets a curated selection of suggested drawings from various categories.
     * Mix of local and remote drawings.
     */
    private fun getSuggestedDrawings(allDrawings: List<DrawingUI>): List<DrawingUI> {
        // Get a diverse selection across categories
        val byCategory = allDrawings.groupBy { it.category }

        return byCategory.values
            .flatMap { categoryDrawings ->
                categoryDrawings.shuffled().take(2) // 2 from each category
            }
            .shuffled()
            .take(8)
    }

    /**
     * Loads categories from the database.
     * Categories are synced from the manifest and stored in Room.
     */
    private fun loadCategories() {
        viewModelScope.launch {
            try {
                drawingDataSource.getCategories()
                    .collect { categories ->
                        _state.value = _state.value.copy(categories = categories)
                    }
            } catch (e: Exception) {
                // Non-fatal - UI will show empty categories
            }
        }
    }

    /**
     * Manually trigger sync (e.g., from pull-to-refresh).
     */
    fun refreshSync() {
        viewModelScope.launch {
            try {
                analyticsManager.logSyncTriggered(triggerType = "manual")
                val syncStartTime = System.currentTimeMillis()

                val result = syncManager.syncDrawings(forceSync = true)

                // Track result
                if (result.success) {
                    val duration = System.currentTimeMillis() - syncStartTime
                    val totalDrawings = result.newDrawingsCount + result.updatedDrawingsCount
                    analyticsManager.logSyncCompleted(duration, totalDrawings)
                } else {
                    analyticsManager.logSyncFailed(result.error ?: "Manual sync failed")
                }
            } catch (e: Exception) {
                analyticsManager.logSyncFailed(e.message ?: "Exception during manual sync")
            }
        }
    }

    // UI event tracking methods
    fun onRecentPaintingTapped(painting: PaintingUI) {
        analyticsManager.logRecentPaintingTapped(painting.id, painting.drawingName)
    }

    fun onNewDrawingExplored(drawing: DrawingUI) {
        val source = if (drawing.isLocal) "local" else "remote"

        // Track unified event
        analyticsManager.logDrawingSelected(
            drawingName = drawing.name,
            drawingId = drawing.id,
            source = source,
            screenContext = "home_new_drawings"
        )

        // Track context-specific event
        analyticsManager.logNewDrawingExplored(drawing.name, drawing.id)
    }

    fun onSuggestedDrawingSelected(drawing: DrawingUI) {
        val source = if (drawing.isLocal) "local" else "remote"

        // Track unified event
        analyticsManager.logDrawingSelected(
            drawingName = drawing.name,
            drawingId = drawing.id,
            source = source,
            screenContext = "home_suggestions"
        )

        // Track context-specific event
        analyticsManager.logSuggestedDrawingSelected(drawing.name, drawing.id)
    }

    fun onPlayModeSelected(modeId: String) {
        analyticsManager.logPlayModeSelected(modeId)
    }

    fun onPlayModeUnavailableTapped(modeId: String) {
        analyticsManager.logPlayModeUnavailableTapped(modeId)
    }

    private companion object {
        const val SYNC_GUARD_MS = 30_000L
    }
}
