package com.pdaa.crayon.paintingdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.entity.PaintingUI
import kotlinx.coroutines.delay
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
    private val paintingId: String,
    private val analyticsManager: AnalyticsManager,
) : ViewModel() {
    private val _paintingState =
        MutableStateFlow<PaintingDetailState>(
            PaintingDetailState.Loading,
        )
    val paintingState: StateFlow<PaintingDetailState> = _paintingState.asStateFlow()

    // Confirmation dialog state
    private val _showDeleteConfirmation = MutableStateFlow(false)
    val showDeleteConfirmation: StateFlow<Boolean> = _showDeleteConfirmation.asStateFlow()

    // Delete result states (for feedback)
    private val _deleteSuccess = MutableStateFlow(false)
    val deleteSuccess: StateFlow<Boolean> = _deleteSuccess.asStateFlow()

    private val _deleteError = MutableStateFlow<String?>(null)
    val deleteError: StateFlow<String?> = _deleteError.asStateFlow()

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
                _paintingState.value =
                    if (painting != null) {
                        // Track detail opened
                        analyticsManager.logPaintingDetailOpened(
                            paintingId = painting.id,
                            drawingName = painting.drawingName,
                        )
                        PaintingDetailState.Success(painting)
                    } else {
                        PaintingDetailState.Error("Painting not found")
                    }
            } catch (e: Exception) {
                _paintingState.value =
                    PaintingDetailState.Error(
                        e.localizedMessage ?: "Unknown error occurred",
                    )
            }
        }
    }

    /**
     * Shows the delete confirmation dialog
     */
    fun showDeleteConfirmation() {
        // Track delete requested
        analyticsManager.logDeletePaintingRequested(paintingId)
        _showDeleteConfirmation.value = true
    }

    /**
     * Hides the delete confirmation dialog
     */
    fun hideDeleteConfirmation() {
        _showDeleteConfirmation.value = false
    }

    /**
     * Deletes the painting after user confirmation
     */
    fun deletePainting() {
        viewModelScope.launch {
            try {
                // Hide confirmation dialog first
                _showDeleteConfirmation.value = false

                // Get painting info before deleting
                val painting = paintingDataSource.getPaintingById(paintingId)
                val drawingName = painting?.drawingName ?: "unknown"

                // Perform deletion
                paintingDataSource.deletePainting(paintingId)

                // Track successful deletion
                analyticsManager.logPaintingDeleted(
                    paintingId = paintingId,
                    drawingName = drawingName,
                )

                // Show success feedback (overlay will handle navigation)
                _deleteSuccess.value = true
            } catch (e: Exception) {
                // Track delete error
                analyticsManager.logPaintingDeleteError(
                    errorMessage = e.message ?: "Unknown error",
                    paintingId = paintingId,
                )

                // Show error feedback
                _deleteError.value = "😢 Error al borrar"

                // Auto-dismiss error after 3 seconds
                delay(CrayonAnimations.AUTO_DISMISS_LONG_MS)
                _deleteError.value = null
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
