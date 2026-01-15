package com.pdaa.crayon.common.utils

/**
 * Utilities for handling category-related operations.
 */
object CategoryUtils {

    /**
     * Maps category IDs to their corresponding emoji icons.
     * Used for visual representation in category chips and headers.
     *
     * @param id The category identifier (e.g., "animals", "shapes")
     * @return The emoji string representing the category
     */
    fun getCategoryEmojiById(id: String): String {
        return when (id.lowercase()) {
            "animals" -> "🐾"
            "shapes" -> "🔷"
            "nature" -> "🌱"
            "food" -> "🍎"
            "vehicles" -> "🚗"
            "characters" -> "👤"
            "objects" -> "🎨"
            else -> "✏️"
        }
    }
}
