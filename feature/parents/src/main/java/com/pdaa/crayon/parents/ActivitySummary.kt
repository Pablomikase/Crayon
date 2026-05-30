package com.pdaa.crayon.parents

import com.pdaa.crayon.entity.PaintingUI

data class ActivitySummary(
    val totalPaintings: Int,
    val totalDrawingsUsed: Int,
    val totalDrawingsAvailable: Int,
    val recentPaintings: List<PaintingUI>,
    val favoriteDrawing: String?,
    val paintingsByCategory: Map<String, Int>,
    val firstPaintingDate: Long?,
    val lastPaintingDate: Long?,
)
