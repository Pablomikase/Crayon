package com.pdaa.crayon.home

import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.entity.PaintingUI
import com.pdaa.crayon.domain.sync.entity.SyncStatus

/**
 * UI state for the Home screen.
 * Displays recent paintings, new drawings, suggested drawings, and categories.
 */
data class HomeState(
    val recentPaintings: List<PaintingUI> = emptyList(),
    val newDrawings: List<DrawingUI> = emptyList(),
    val suggestedDrawings: List<DrawingUI> = emptyList(),
    val allDrawings: List<DrawingUI> = emptyList(),
    val syncStatus: SyncStatus = SyncStatus.NOT_SYNCED,
    val isLoading: Boolean = true,
    val error: String? = null
)
