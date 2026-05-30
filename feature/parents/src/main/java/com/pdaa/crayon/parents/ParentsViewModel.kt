package com.pdaa.crayon.parents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.PaintingDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

sealed class ParentsState {
    data object Loading : ParentsState()
    data class Success(val summary: ActivitySummary) : ParentsState()
    data class Error(val message: String) : ParentsState()
}

private const val RECENT_PAINTINGS_COUNT = 5

class ParentsViewModel(
    private val paintingDataSource: PaintingDataSource,
    private val drawingDataSource: DrawingLocalDataSource,
    private val analyticsManager: AnalyticsManager,
) : ViewModel() {

    private val _state = MutableStateFlow<ParentsState>(ParentsState.Loading)
    val state: StateFlow<ParentsState> = _state.asStateFlow()

    init {
        loadActivitySummary()
    }

    private fun loadActivitySummary() {
        viewModelScope.launch {
            combine(
                paintingDataSource.getAllPaintings(),
                drawingDataSource.getAllDrawings(),
            ) { paintings, drawings ->
                val drawingNameToCategory = drawings.associate { it.name to it.category }

                val paintingsByDrawing = paintings.groupBy { it.drawingName }
                val favoriteDrawing = paintingsByDrawing
                    .maxByOrNull { it.value.size }
                    ?.key

                val paintingsByCategory = paintings
                    .groupBy { drawingNameToCategory[it.drawingName] ?: "unknown" }
                    .mapValues { it.value.size }

                val sortedByDate = paintings.sortedByDescending { it.createdAt }

                ActivitySummary(
                    totalPaintings = paintings.size,
                    totalDrawingsUsed = paintingsByDrawing.keys.size,
                    totalDrawingsAvailable = drawings.size,
                    recentPaintings = sortedByDate.take(RECENT_PAINTINGS_COUNT),
                    favoriteDrawing = favoriteDrawing,
                    paintingsByCategory = paintingsByCategory,
                    firstPaintingDate = sortedByDate.lastOrNull()?.createdAt,
                    lastPaintingDate = sortedByDate.firstOrNull()?.createdAt,
                )
            }
                .catch { _state.value = ParentsState.Error(it.message ?: "Unknown error") }
                .collect { summary ->
                    analyticsManager.logParentsSummaryViewed(
                        summary.totalPaintings,
                        summary.totalDrawingsUsed,
                    )
                    _state.value = ParentsState.Success(summary)
                }
        }
    }
}
