package com.pdaa.crayon.paintings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.data.DrawingCatalogRepository
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.paintings.data.PaintingCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class PaintingsViewModel(
    private val paintingDataSource: PaintingDataSource,
    private val catalogRepository: DrawingCatalogRepository
) : ViewModel() {

    private val catalog = catalogRepository.getAllDrawings()

    private val _paintingList = MutableStateFlow(PaintingsListState())
    val paintingList: StateFlow<PaintingsListState> = _paintingList.asStateFlow()

    init {
        requestPaintingsList()
    }

    private fun requestPaintingsList() {
        viewModelScope.launch {
            paintingDataSource.getAllPaintings()
                .onStart {
                    _paintingList.value = PaintingsListState(isLoading = true)
                }.catch {
                    _paintingList.value =
                        PaintingsListState(error = it.localizedMessage ?: "undefined error")
                }.collect { paintingsInDB ->
                    val categories = mutableListOf<PaintingCategory>()
                    catalog.forEachIndexed { index, drawing ->
                        val drawingPaintings = paintingsInDB.filter { it.drawingName == drawing.name }
                        if (drawingPaintings.isNotEmpty()) {
                            categories.add(
                                PaintingCategory(
                                    name = drawing.name,
                                    paintings = drawingPaintings,
                                    isExpanded = index == 0 // First category expanded by default
                                )
                            )
                        }
                    }
                    _paintingList.value = PaintingsListState(data = categories)
                }
        }
    }

    /**
     * Toggles the expanded state of a category
     * @param categoryName The name of the category to toggle
     */
    fun toggleCategory(categoryName: String) {
        val currentState = _paintingList.value
        val updatedCategories = currentState.data.map { category ->
            if (category.name == categoryName) {
                category.copy(isExpanded = !category.isExpanded)
            } else {
                category
            }
        }
        _paintingList.value = currentState.copy(data = updatedCategories)
    }
}
