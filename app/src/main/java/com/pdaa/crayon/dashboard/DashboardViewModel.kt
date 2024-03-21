package com.pdaa.crayon.dashboard

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.R
import com.pdaa.crayon.dashboard.stateEntities.DrawingListState
import com.pdaa.crayon.dashboard.stateEntities.PaintingsListState
import com.pdaa.crayon.database.CrayonDataSource
import com.pdaa.crayon.ui.models.DrawingsLibrary
import com.pdaa.crayon.ui.models.PaintingUI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val applicationContext: Context,
    private val crayonDataSource: CrayonDataSource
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


    private val _paintingList: MutableState<PaintingsListState> =
        mutableStateOf(PaintingsListState())
    val paintingList: State<PaintingsListState> = _paintingList

    private val _drawingList: MutableStateFlow<DrawingListState> =
        MutableStateFlow(DrawingListState())
    val drawingList: StateFlow<DrawingListState> = _drawingList


    init {
        requestPaintingsList()
        requestDrawingsList()
    }

    private fun requestPaintingsList() {
        viewModelScope.launch {
            crayonDataSource.getAllPaintings()
                .onStart {
                    _paintingList.value = PaintingsListState(isLoading = true)
                }.catch {
                    _paintingList.value =
                        PaintingsListState(error = it.localizedMessage ?: "un defined error")
                }.collect { paintingsInDB ->
                    val filteredList = mutableListOf(listOf<PaintingUI>())
                    DrawingsLibrary.cataloge.forEach { drawing ->
                        filteredList.add(paintingsInDB.filter { it.drawingName == drawing.name })
                    }
                    _paintingList.value = PaintingsListState(data = filteredList)
                }
        }
    }

    private fun requestDrawingsList() {
        viewModelScope.launch {
            crayonDataSource.getAllDrawings()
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