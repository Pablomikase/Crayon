package com.pdaa.crayon.ui

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.PaintingUI
import com.pdaa.crayon.ui.dashboard.R
import com.pdaa.crayon.ui.stateEntities.DrawingListState
import com.pdaa.crayon.ui.stateEntities.PaintingsListState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val applicationContext: Context,
    private val paintingDataSource: PaintingDataSource,
    private val drawingDataSource: DrawingLocalDataSource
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
            paintingDataSource.getAllPaintings()
                .onStart {
                    _paintingList.value = PaintingsListState(isLoading = true)
                }.catch {
                    _paintingList.value =
                        PaintingsListState(error = it.localizedMessage ?: "un defined error")
                }.collect { paintingsInDB ->
                    val filteredList = mutableListOf(listOf<PaintingUI>())
                    cataloge.forEach { drawing ->
                        filteredList.add(paintingsInDB.filter { it.drawingName == drawing.name })
                    }
                    _paintingList.value = PaintingsListState(data = filteredList)
                }
        }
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

val cataloge = listOf<Drawing>(
        //Animales
        Drawing(name = "Ardilla", sourceId = R.drawable.drawing_animals_ardilla),
        Drawing(name = "Buho", sourceId = R.drawable.drawing_animals_buho),
        Drawing(name = "Elefante", sourceId = R.drawable.drawing_animals_elefante),
        Drawing(name = "Jirafa", sourceId = R.drawable.drawing_animals_jirafa),
        Drawing(name = "Leon", sourceId = R.drawable.drawing_animals_leon),
        Drawing(name = "Mono", sourceId = R.drawable.drawing_animals_monoraro),
        Drawing(name = "Oso", sourceId = R.drawable.drawing_animals_oso),
        Drawing(name = "Oso Feliz", sourceId = R.drawable.drawing_animals_oso2),
        Drawing(name = "Perro", sourceId = R.drawable.drawing_animals_perro),
        Drawing(name = "Zorro", sourceId = R.drawable.drawing_animals_zorro),
        Drawing(name = "Pollito", sourceId = R.drawable.drawing_animals_pollito),
        Drawing(name = "koala", sourceId = R.drawable.drawing_animals_coala),
        Drawing(name = "Elefantito", sourceId = R.drawable.drawing_animals_elefante),
        Drawing(name = "Gato", sourceId = R.drawable.drawing_animals_gato),
        Drawing(name = "Gatito", sourceId = R.drawable.drawing_animals_gato2),
        Drawing(name = "Leon Mirando", sourceId = R.drawable.drawing_animals_leon2),
        Drawing(name = "Perrito", sourceId = R.drawable.drawing_animals_perro2),
        Drawing(name = "Perro peludo", sourceId = R.drawable.drawing_animals_perropeludo),
        Drawing(name = "Pollito y su hijo", sourceId = R.drawable.drawing_animals_pollito2),
        Drawing(name = "Venado", sourceId = R.drawable.drawing_animals_venado),
        Drawing(name = "Venado feliz", sourceId = R.drawable.drawing_animals_venado2),
        Drawing(name = "Zorro feliz", sourceId = R.drawable.drawing_animals_zorro),
    )
