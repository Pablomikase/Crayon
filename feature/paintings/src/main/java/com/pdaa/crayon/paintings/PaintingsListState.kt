package com.pdaa.crayon.paintings

import com.pdaa.crayon.entity.PaintingUI

data class PaintingsListState(
    val data: List<List<PaintingUI>> = listOf(),
    val error: String = "",
    val isLoading: Boolean = false
)
