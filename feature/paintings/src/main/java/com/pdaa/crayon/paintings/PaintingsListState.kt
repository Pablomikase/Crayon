package com.pdaa.crayon.paintings

import com.pdaa.crayon.paintings.data.PaintingCategory

data class PaintingsListState(
    val data: List<PaintingCategory> = listOf(),
    val error: String = "",
    val isLoading: Boolean = false,
)
