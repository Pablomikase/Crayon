package com.pdaa.crayon.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.common.utils.LocalizationUtils
import com.pdaa.crayon.data.DrawingCatalogRepository
import com.pdaa.crayon.data.DrawingDownloadManager
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.domain.sync.data.DrawingSyncManager
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.ui.dashboard.R
import com.pdaa.crayon.ui.drawings.data.DrawingCategory
import com.pdaa.crayon.ui.stateEntities.DrawingListState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import timber.log.Timber

class DashboardViewModel(
    private val applicationContext: Context,
    private val drawingDataSource: DrawingLocalDataSource,
    private val catalogRepository: DrawingCatalogRepository,
    private val syncManager: DrawingSyncManager,
    val downloadManager: DrawingDownloadManager,
    private val analyticsManager: AnalyticsManager,
) : ViewModel() {

    companion object {
        val SCREENS = listOf(
            BottomNavigationBarItem(
                name = DestinationNames.HOME,
                descriptionId = R.string.bottom_navigation_home_description,
                iconId = R.drawable.ic_home,
            ),
            BottomNavigationBarItem(
                name = DestinationNames.DRAWINGS,
                descriptionId = R.string.bottom_navigation_dashboard_description,
                iconId = R.drawable.ic_drawings,
            ),
            BottomNavigationBarItem(
                name = DestinationNames.PAINTINGS,
                descriptionId = R.string.bottom_navigation_gallery_description,
                iconId = R.drawable.ic_paintings_painted,
            ),
            /*BottomNavigationBarItem(
                name = DestinationNames.SETTINGS,
                descriptionId = R.string.bottom_navigation_options_description,
                icon = Icons.Filled.Settings
            )*/
        )
    }

    private val _drawingList = MutableStateFlow(DrawingListState())
    val drawingList: StateFlow<DrawingListState> = _drawingList.asStateFlow()

    // Separate flow for selected categories to enable reactive filtering
    private val _selectedCategoriesFlow = MutableStateFlow<Set<String>>(emptySet())

    init {
        initializeLocalDrawingsIfNeeded()
        requestDrawingsList()
        checkAndSyncIfNeeded()
    }

    private fun initializeLocalDrawingsIfNeeded() {
        viewModelScope.launch {
            try {
                // Check if database has any drawings
                val existingIds = drawingDataSource.getAllRemoteDrawingIds()

                // Get all drawings to check if we have local drawings
                drawingDataSource.getAllDrawings()
                    .catch { /* Ignore errors */ }
                    .collect { drawings ->
                        // If no local drawings exist, initialize them from catalog
                        if (drawings.none { it.isLocal }) {
                            val catalog = catalogRepository.getAllDrawings()
                            drawingDataSource.saveDrawings(catalog)
                        }
                        // Cancel collection after first check
                        return@collect
                    }
            } catch (e: Exception) {
                // Ignore initialization errors
            }
        }
    }

    private fun requestDrawingsList() {
        viewModelScope.launch {
            kotlinx.coroutines.flow.combine(
                drawingDataSource.getAllDrawings(),
                drawingDataSource.getCategories(),
                _selectedCategoriesFlow,
            ) { drawings, categories, selectedCategories ->
                Triple(drawings, categories, selectedCategories)
            }
                .onStart {
                    _drawingList.value = DrawingListState(isLoading = true)
                    Timber.d("DashboardViewModel: Loading drawings...")
                }.catch {
                    Timber.e(it, "DashboardViewModel: Error loading drawings")
                    _drawingList.value =
                        DrawingListState(error = it.localizedMessage ?: "undefined error")
                }.collect { (allDrawings, allCategories, selectedCategories) ->
                    val localCount = allDrawings.count { it.isLocal }
                    val remoteCount = allDrawings.count { !it.isLocal }
                    Timber.d(
                        "DashboardViewModel: Received ${allDrawings.size} drawings (local: $localCount, remote: $remoteCount)",
                    )
                    Timber.d("DashboardViewModel: Selected categories: $selectedCategories")

                    // Log remote drawings for debugging
                    allDrawings.filter { !it.isLocal }.take(5).forEach { drawing ->
                        Timber.d("Remote drawing: ${drawing.id}, thumbnailUrl: ${drawing.thumbnailUrl}")
                    }

                    // Filter drawings based on selected categories
                    val filteredDrawings = if (selectedCategories.isEmpty()) {
                        // No filters: show all drawings
                        allDrawings
                    } else {
                        // Filter drawings by selected categories
                        allDrawings.filter { it.category in selectedCategories }
                    }

                    Timber.d("DashboardViewModel: Filtered ${filteredDrawings.size} drawings from ${allDrawings.size}")

                    // Sort by addedDate descending (most recent first)
                    val sortedDrawings = filteredDrawings.sortedByDescending { drawing ->
                        try {
                            drawing.addedDate
                        } catch (e: Exception) {
                            "" // Fallback for parse errors
                        }
                    }

                    _drawingList.value = DrawingListState(
                        drawings = sortedDrawings,
                        categories = allCategories,
                        selectedCategories = selectedCategories,
                        data = allDrawings, // Keep for backward compatibility
                    )
                }
        }
    }

    /**
     * Checks manifest version and triggers sync if needed.
     * Makes a direct GET call to the server when user enters the app.
     * This is independent from WorkManager weekly sync.
     */
    private fun checkAndSyncIfNeeded() {
        viewModelScope.launch {
            try {
                Timber.d("DashboardViewModel: === SYNC STARTED ===")
                Timber.d("DashboardViewModel: Checking if sync is needed...")

                // Show loading state
                _drawingList.value = _drawingList.value.copy(isLoading = true)

                // Trigger sync and WAIT for result (not fire-and-forget anymore)
                val syncResult = syncManager.syncDrawings(forceSync = false)

                Timber.d("DashboardViewModel: === SYNC COMPLETED ===")
                Timber.d("DashboardViewModel: Sync success: ${syncResult.success}")
                Timber.d("DashboardViewModel: New drawings: ${syncResult.newDrawingsCount}")
                Timber.d("DashboardViewModel: Updated drawings: ${syncResult.updatedDrawingsCount}")
                Timber.d("DashboardViewModel: Failed drawings: ${syncResult.failedDrawingsCount}")

                if (syncResult.error != null) {
                    Timber.e("DashboardViewModel: Sync error: ${syncResult.error}")
                }

                // The UI will update via Flow when DB changes
                // Loading state will be cleared by requestDrawingsList's onStart
            } catch (e: Exception) {
                Timber.e(e, "DashboardViewModel: === SYNC EXCEPTION ===")
                Timber.e(e, "DashboardViewModel: Exception details: ${e.message}")
                e.printStackTrace()

                // Clear loading state on error
                _drawingList.value = _drawingList.value.copy(
                    isLoading = false,
                    error = "Error sincronizando: ${e.message}",
                )
            }
        }
    }

    /**
     * Groups drawings by category for expandable category UI
     * Separates local drawings into their own category and uses backend categories for remote drawings
     *
     * @param drawings Flat list of all drawings (local + remote)
     * @return List of DrawingCategory with local drawings first, then remote categories
     */
    private fun groupDrawingsByCategory(drawings: List<DrawingUI>): List<DrawingCategory> {
        val categories = mutableListOf<DrawingCategory>()

        // Separate local and remote drawings
        val localDrawings = drawings.filter { it.isLocal }
        val remoteDrawings = drawings.filter { !it.isLocal }

        // Category 1: Local drawings (if any exist)
        if (localDrawings.isNotEmpty()) {
            categories.add(
                DrawingCategory(
                    categoryKey = "local",
                    categoryName = LocalizationUtils.getLocalizedCategoryName(
                        context = applicationContext,
                        categoryId = "local",
                    ),
                    emoji = "📝",
                    drawings = localDrawings,
                    isExpanded = true, // Local category expanded by default
                ),
            )
        }

        // Category emoji mapping (language-independent)
        val categoryEmojiMap = mapOf(
            "animals" to "🐾",
            "shapes" to "🔷",
            "nature" to "🌱",
            "food" to "🍎",
            "vehicles" to "🚗",
            "characters" to "👤",
            "objects" to "🎨",
        )

        // Group remote drawings by category
        val remoteByCategory = remoteDrawings.groupBy { it.category }

        // Add each remote category (only if it has drawings)
        categoryEmojiMap.forEach { (categoryId, emoji) ->
            val categoryDrawings = remoteByCategory[categoryId] ?: emptyList()
            if (categoryDrawings.isNotEmpty()) {
                categories.add(
                    DrawingCategory(
                        categoryKey = categoryId,
                        categoryName = LocalizationUtils.getLocalizedCategoryName(
                            context = applicationContext,
                            categoryId = categoryId,
                        ),
                        emoji = emoji,
                        drawings = categoryDrawings,
                        isExpanded = false, // Remote categories collapsed by default
                    ),
                )
            }
        }

        Timber.d(
            "DashboardViewModel: Grouped into ${categories.size} categories (${localDrawings.size} local, ${remoteDrawings.size} remote)",
        )

        return categories
    }

    /**
     * Toggles the expanded/collapsed state of a category
     * @Deprecated Use toggleCategoryFilter for new filtered view
     * @param categoryKey The key of the category to toggle (e.g., "animals")
     */
    @Deprecated("Use toggleCategoryFilter instead", ReplaceWith("toggleCategoryFilter(categoryKey)"))
    fun toggleDrawingCategory(categoryKey: String) {
        // Legacy method - no longer used with new filtered view
        // Kept for backward compatibility only
    }

    /**
     * Toggles a category filter for multi-select filtering
     *
     * @param categoryId The ID of the category to toggle (e.g., "animals")
     */
    fun toggleCategoryFilter(categoryId: String) {
        val currentSelected = _selectedCategoriesFlow.value
        val newSelected = if (categoryId in currentSelected) {
            // Deselect
            analyticsManager.logDrawingCategoryFilterRemoved(categoryId)
            currentSelected - categoryId
        } else {
            // Select
            analyticsManager.logDrawingCategoryFilterAdded(categoryId)
            currentSelected + categoryId
        }

        // Update the flow - this will trigger re-filtering via combine
        _selectedCategoriesFlow.value = newSelected
    }

    /**
     * Checks if a drawing's SVG is already downloaded locally.
     *
     * @param drawing Drawing to check
     * @return true if SVG file exists and is valid
     */
    suspend fun isDrawingDownloaded(drawing: Drawing): Boolean = downloadManager.isDrawingDownloaded(drawing)

    // UI event tracking methods
    fun onDrawingSelected(drawing: DrawingUI) {
        val source = if (drawing.isLocal) "local" else "remote"
        analyticsManager.logDrawingSelected(drawing.name, drawing.id, source, "catalog")
    }

    fun onRemoteDrawingDownloadStarted(drawing: DrawingUI) {
        analyticsManager.logRemoteDrawingDownloadStarted(drawing.name, drawing.id)
    }

    fun onRemoteDrawingDownloadCompleted(drawing: DrawingUI, durationMs: Long) {
        analyticsManager.logRemoteDrawingDownloadCompleted(drawing.name, durationMs)
    }

    fun onRemoteDrawingDownloadFailed(drawing: DrawingUI, errorMessage: String) {
        analyticsManager.logRemoteDrawingDownloadFailed(drawing.name, errorMessage)
    }
}

data class BottomNavigationBarItem(val name: DestinationNames, val descriptionId: Int, val iconId: Int)

enum class DestinationNames {
    HOME,
    DRAWINGS,
    PAINTINGS,
    SETTINGS,
}
