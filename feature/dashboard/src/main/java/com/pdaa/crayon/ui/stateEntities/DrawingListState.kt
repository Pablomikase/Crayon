package com.pdaa.crayon.ui.stateEntities

import com.pdaa.crayon.entity.DrawingUI


data class DrawingListState(
    val data: List<DrawingUI> = listOf(),
    val error: String = "",
    val isLoading: Boolean = false
)
