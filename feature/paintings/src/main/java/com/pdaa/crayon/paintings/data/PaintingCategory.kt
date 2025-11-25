package com.pdaa.crayon.paintings.data

import com.pdaa.crayon.entity.PaintingUI

/**
 * Represents a category of paintings with expandable/collapsible state
 *
 * @property name The name of the category (from drawingName)
 * @property paintings List of paintings in this category
 * @property isExpanded Whether the category is currently expanded to show paintings
 */
data class PaintingCategory(
    val name: String,
    val paintings: List<PaintingUI>,
    val isExpanded: Boolean = false
)
