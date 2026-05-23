package com.pdaa.crayon.paintings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.entity.BlankDrawing
import com.pdaa.crayon.entity.PaintingUI
import com.pdaa.crayon.paintings.data.PaintingCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class PaintingsViewModel(
    private val paintingDataSource: PaintingDataSource,
    private val drawingDataSource: DrawingLocalDataSource,
    private val analyticsManager: AnalyticsManager,
) : ViewModel() {
    private val _paintingList = MutableStateFlow(PaintingsListState())
    val paintingList: StateFlow<PaintingsListState> = _paintingList.asStateFlow()

    init {
        requestPaintingsList()
    }

    private fun requestPaintingsList() {
        viewModelScope.launch {
            combine(
                paintingDataSource.getAllPaintings(),
                drawingDataSource.getAllDrawings(),
            ) { paintings, drawings ->
                Pair(paintings, drawings)
            }.onStart {
                _paintingList.value = PaintingsListState(isLoading = true)
            }.catch {
                _paintingList.value =
                    PaintingsListState(error = it.localizedMessage ?: "undefined error")
            }.collect { (paintingsInDB, allDrawings) ->
                val blankPaintings = paintingsInDB.filter { it.drawingName.isEmpty() }
                val templateCategories = mutableListOf<PaintingCategory>()

                allDrawings.forEach { drawing ->
                    if (drawing.id == BlankDrawing.ID) return@forEach
                    val drawingPaintings =
                        paintingsInDB.filter { it.drawingName == drawing.name }
                    if (drawingPaintings.isNotEmpty()) {
                        templateCategories +=
                            PaintingCategory(
                                name = drawing.name,
                                paintings = drawingPaintings,
                                isExpanded = false,
                                drawingSourceId = drawing.sourceId,
                                drawingThumbnailUrl = drawing.thumbnailUrl,
                                drawingThumbnailPath = drawing.thumbnailPath,
                                isLocalDrawing = drawing.isLocal,
                            )
                    }
                }

                val ordered =
                    buildList {
                        if (blankPaintings.isNotEmpty()) {
                            add(
                                PaintingCategory(
                                    name = BlankDrawing.ID,
                                    paintings = blankPaintings,
                                    isExpanded = true,
                                    isBlankCanvas = true,
                                ),
                            )
                        }
                        templateCategories.forEachIndexed { idx, c ->
                            add(
                                if (idx == 0 && blankPaintings.isEmpty()) {
                                    c.copy(isExpanded = true)
                                } else {
                                    c
                                },
                            )
                        }
                    }
                _paintingList.value = PaintingsListState(data = ordered)
            }
        }
    }

    fun toggleCategory(categoryName: String) {
        val currentCategories = _paintingList.value.data
        val updatedCategories =
            currentCategories.map { category ->
                if (category.name == categoryName) {
                    val newExpanded = !category.isExpanded

                    // Track toggle event
                    if (newExpanded) {
                        analyticsManager.logPaintingCategoryExpanded(
                            category.name,
                            category.paintings.size,
                        )
                    } else {
                        analyticsManager.logPaintingCategoryCollapsed(category.name)
                    }

                    category.copy(isExpanded = newExpanded)
                } else {
                    category
                }
            }
        _paintingList.value = _paintingList.value.copy(data = updatedCategories)
    }

    // UI event tracking method
    fun onPaintingSelectedForDetail(painting: PaintingUI) {
        analyticsManager.logPaintingSelectedForDetail(painting.id, painting.drawingName)
    }
}
