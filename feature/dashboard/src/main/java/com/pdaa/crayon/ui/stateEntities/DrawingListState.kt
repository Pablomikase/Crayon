package com.pdaa.crayon.ui.stateEntities

import com.pdaa.crayon.entity.DrawingUI


data class DrawingListState(
    var data: List<DrawingUI> = listOf(),
    var error: String = "",
    var isLoading :Boolean = false
)
