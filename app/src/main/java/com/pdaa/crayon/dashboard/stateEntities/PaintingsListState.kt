package com.pdaa.crayon.dashboard.stateEntities

import com.pdaa.crayon.ui.models.PaintingUI

data class PaintingsListState(
    val data: List<List<PaintingUI>> = listOf(),
    val error:String = "",
    val isLoading: Boolean = false
)
