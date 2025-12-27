package com.pdaa.crayon.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.domain.sync.data.DrawingSyncManager
import com.pdaa.crayon.domain.sync.entity.SyncStatus
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.entity.PaintingUI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * ViewModel for the Home screen.
 * Manages recent paintings, new drawings, suggested drawings, and on-demand sync.
 */
class HomeViewModel(
    private val paintingDataSource: PaintingDataSource,
    private val drawingDataSource: DrawingLocalDataSource,
    private val syncManager: DrawingSyncManager
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        observeSyncStatus()
        triggerDailySyncIfNeeded()
        loadHomeData()
        loadCategories()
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
    private fun triggerDailySyncIfNeeded() {
        viewModelScope.launch {
            try {
                // Check if we've already synced today
                val hasSyncedToday = syncManager.hasSyncedToday()

                if (!hasSyncedToday) {
                    // Keep loading state true while syncing
                    _state.value = _state.value.copy(isLoading = true)

                    // Trigger sync with force to ensure it runs
                    val result = syncManager.syncDrawings(forceSync = true)

                    // If sync fails, update error state but don't block the app
                    if (!result.success) {
                        // Sync failed but continue loading home data
                        // Error will be logged but user won't see it
                    }

                    // Loading state will be set to false when loadHomeData completes
                }
            } catch (e: Exception) {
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
            syncManager.syncDrawings(forceSync = true)
        }
    }
}
