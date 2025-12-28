package com.pdaa.crayon.paintings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.PaintingDataSource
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
    private val drawingDataSource: DrawingLocalDataSource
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
                drawingDataSource.getAllDrawings()
            ) { paintings, drawings ->
                Pair(paintings, drawings)
            }
                .onStart {
                    _paintingList.value = PaintingsListState(isLoading = true)
                }.catch {
                    _paintingList.value =
                        PaintingsListState(error = it.localizedMessage ?: "undefined error")
                }.collect { (paintingsInDB, allDrawings) ->
                    val categories = mutableListOf<PaintingCategory>()
                    allDrawings.forEachIndexed { index, drawing ->
                        val drawingPaintings = paintingsInDB.filter { it.drawingName == drawing.name }
                        if (drawingPaintings.isNotEmpty()) {
                            categories.add(
                                PaintingCategory(
                                    name = drawing.name,
                                    paintings = drawingPaintings,
                                    isExpanded = index == 0,  // Only first category expanded
                                    drawingSourceId = drawing.sourceId,
                                    drawingThumbnailUrl = drawing.thumbnailUrl,
                                    drawingThumbnailPath = drawing.thumbnailPath,
                                    isLocalDrawing = drawing.isLocal
                                )
                            )
                        }
                    }
                    _paintingList.value = PaintingsListState(data = categories)
                }
        }
    }

    fun toggleCategory(categoryName: String) {
        val currentCategories = _paintingList.value.data
        val updatedCategories = currentCategories.map { category ->
            if (category.name == categoryName) {
                category.copy(isExpanded = !category.isExpanded)
            } else {
                category
            }
        }
        _paintingList.value = _paintingList.value.copy(data = updatedCategories)
    }
}
