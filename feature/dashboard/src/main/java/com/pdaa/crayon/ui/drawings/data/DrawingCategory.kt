package com.pdaa.crayon.ui.drawings.data

import com.pdaa.crayon.entity.DrawingUI

/**
 * Represents a category of drawings with expandable/collapsible state
 * Used for Material 3 Expressive expandable category UI
 *
 * @param categoryKey Unique identifier for the category (e.g., "animals", "nature")
 * @param categoryName Localized display name (e.g., "Animales", "Naturaleza")
 * @param emoji Visual identifier emoji for kid-friendly navigation (e.g., "🐾", "🌱")
 * @param drawings List of drawings in this category
 * @param isExpanded Whether the category is currently expanded to show drawings
 */
data class DrawingCategory(
    val categoryKey: String,
    val categoryName: String,
    val emoji: String,
    val drawings: List<DrawingUI>,
    val isExpanded: Boolean = false,
)
