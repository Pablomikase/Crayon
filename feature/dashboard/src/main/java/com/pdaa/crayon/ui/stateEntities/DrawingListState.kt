package com.pdaa.crayon.ui.stateEntities

import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.ui.drawings.data.DrawingCategory


data class DrawingListState(
    val data: List<DrawingUI> = listOf(),          // Flat list for backward compatibility
    val categories: List<DrawingCategory> = listOf(), // Categorized data for expandable UI
    val error: String = "",
    val isLoading: Boolean = false
)
