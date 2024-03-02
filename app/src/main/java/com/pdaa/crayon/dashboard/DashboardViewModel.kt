package com.pdaa.crayon.dashboard

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.dashboard.stateEntities.PaintingsListState
import com.pdaa.crayon.database.CrayonDataSource
import com.pdaa.crayon.ui.models.PaintingUI
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val applicationContext: Context,
    private val crayonDataSource: CrayonDataSource
    ): ViewModel() {

    private val _paintingList: MutableState<PaintingsListState> = mutableStateOf(PaintingsListState())
    val paintingList: State<PaintingsListState> = _paintingList

    init {

        requestPaintingsListCol()
    }

    private fun requestPaintingsListCol() {
        viewModelScope.launch {
            crayonDataSource.getAllPaintings()
                .onStart {
                    _paintingList.value = PaintingsListState(isLoading = true)
                }.catch {
                    _paintingList.value = PaintingsListState(error = it.localizedMessage ?: "un defined error")
                }.collect{
                    _paintingList.value = PaintingsListState(data = it)
                }
        }
    }

    private fun requestPaintingsList(): Flow<List<PaintingUI>> = flow{
        val paintings = mutableListOf<PaintingUI>()
        crayonDataSource.getAllPaintings().collect{
            paintings.addAll(it)
        }
        emit(paintings)
    }




}