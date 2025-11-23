package com.pdaa.crayon.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.data.DrawingCatalogRepository
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.ui.dashboard.R
import com.pdaa.crayon.ui.stateEntities.DrawingListState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val applicationContext: Context,
    private val drawingDataSource: DrawingLocalDataSource,
    private val catalogRepository: DrawingCatalogRepository
) : ViewModel() {

    companion object {
        val SCREENS = listOf(
            BottomNavigationBarItem(
                name = DestinationNames.DRAWINGS,
                descriptionId = R.string.bottom_navigation_dashboard_button_description,
                iconId = R.drawable.ic_drawings
            ),
            BottomNavigationBarItem(
                name = DestinationNames.PAINTINGS,
                descriptionId = R.string.bottom_navigation_dalery_button_description,
                iconId = R.drawable.ic_paintings_painted
            ),
            /*BottomNavigationBarItem(
                name = DestinationNames.SETTINGS,
                descriptionId = R.string.bottom_navigation_options_button_description,
                icon = Icons.Filled.Settings
            )*/
        )
    }


    private val _drawingList = MutableStateFlow(DrawingListState())
    val drawingList: StateFlow<DrawingListState> = _drawingList.asStateFlow()


    init {
        requestDrawingsList()
    }

    private fun requestDrawingsList() {
        viewModelScope.launch {
            drawingDataSource.getAllDrawings()
                .onStart {
                    _drawingList.value = DrawingListState(isLoading = true)
                }.catch {
                    _drawingList.value =
                        DrawingListState(error = it.localizedMessage ?: "undefined error")
                }.collect {
                    _drawingList.value = DrawingListState(data = it)
                }
        }
    }


}

data class BottomNavigationBarItem(
    val name: DestinationNames,
    val descriptionId: Int,
    val iconId: Int,
    var isSelected: Boolean = false
)

enum class DestinationNames {
    DRAWINGS, PAINTINGS, SETTINGS
}
