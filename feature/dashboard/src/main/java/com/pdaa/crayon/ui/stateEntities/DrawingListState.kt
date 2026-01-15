package com.pdaa.crayon.ui.stateEntities

import com.pdaa.crayon.domain.sync.entity.DrawingCategory
import com.pdaa.crayon.entity.DrawingUI

data class DrawingListState(
    val drawings: List<DrawingUI> = listOf(),           // Flat filtered list
    val categories: List<DrawingCategory> = listOf(),   // All available categories
    val selectedCategories: Set<String> = emptySet(),   // Selected category IDs for filtering
    val data: List<DrawingUI> = listOf(),               // @Deprecated - kept for backward compatibility
    val error: String = "",
    val isLoading: Boolean = false
)
