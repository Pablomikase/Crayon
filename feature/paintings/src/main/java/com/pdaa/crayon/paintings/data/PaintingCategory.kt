package com.pdaa.crayon.paintings.data

import com.pdaa.crayon.entity.PaintingUI

/**
 * Represents a category of paintings with expandable/collapsible state
 *
 * @property name The name of the category (from drawingName)
 * @property paintings List of paintings in this category
 * @property isExpanded Whether the category is currently expanded to show paintings
 * @property drawingSourceId Drawable resource ID for local drawings (null for remote)
 * @property drawingThumbnailUrl Remote URL for drawing thumbnail (null for local)
 * @property drawingThumbnailPath Local file path for downloaded thumbnail (null if not downloaded)
 * @property isLocalDrawing Whether this is a local or remote drawing
 * @property isBlankCanvas True for the special "Blank canvas" category (drawingName empty)
 */
data class PaintingCategory(
    val name: String,
    val paintings: List<PaintingUI>,
    val isExpanded: Boolean = false,
    val drawingSourceId: Int? = null,
    val drawingThumbnailUrl: String? = null,
    val drawingThumbnailPath: String? = null,
    val isLocalDrawing: Boolean = true,
    val isBlankCanvas: Boolean = false,
)
