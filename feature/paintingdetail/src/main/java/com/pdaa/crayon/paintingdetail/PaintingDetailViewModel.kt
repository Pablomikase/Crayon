package com.pdaa.crayon.paintingdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.entity.PaintingUI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the painting detail screen.
 * Loads and manages the state of a single painting.
 *
 * @param paintingDataSource Data source for painting operations
 * @param paintingId ID of the painting to display
 */
class PaintingDetailViewModel(
    private val paintingDataSource: PaintingDataSource,
    private val paintingId: String
) : ViewModel() {

    private val _paintingState = MutableStateFlow<PaintingDetailState>(
        PaintingDetailState.Loading
    )
    val paintingState: StateFlow<PaintingDetailState> = _paintingState.asStateFlow()

    init {
        loadPainting()
    }

    /**
     * Loads the painting from the data source
     */
    private fun loadPainting() {
        viewModelScope.launch {
            try {
                val painting = paintingDataSource.getPaintingById(paintingId)
                _paintingState.value = if (painting != null) {
                    PaintingDetailState.Success(painting)
                } else {
                    PaintingDetailState.Error("Painting not found")
                }
            } catch (e: Exception) {
                _paintingState.value = PaintingDetailState.Error(
                    e.localizedMessage ?: "Unknown error occurred"
                )
            }
        }
    }
}

/**
 * Sealed class representing the different states of the painting detail screen
 */
sealed class PaintingDetailState {
    /** Loading state while fetching the painting */
    object Loading : PaintingDetailState()

    /** Success state with the painting data */
    data class Success(val painting: PaintingUI) : PaintingDetailState()

    /** Error state with error message */
    data class Error(val message: String) : PaintingDetailState()
}
