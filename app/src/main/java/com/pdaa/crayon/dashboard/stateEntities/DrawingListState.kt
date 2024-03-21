package com.pdaa.crayon.dashboard.stateEntities

import com.pdaa.crayon.ui.models.DrawingUI

data class DrawingListState(
    var data: List<DrawingUI> = listOf(),
    var error: String = "",
    var isLoading :Boolean = false
)
