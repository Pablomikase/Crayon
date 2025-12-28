package com.pdaa.crayon.common.utils

import com.pdaa.crayon.domain.sync.entity.DrawingCategory
import com.pdaa.crayon.entity.DrawingUI
import java.util.Locale

/**
 * Utilities for handling localization in the app.
 * These functions are pure and testable without Android dependencies.
 */
object LocalizationUtils {

    /**
     * Gets the localized name for a drawing based on the current system locale.
     *
     * @param drawing The drawing with both name (Spanish) and nameEn (English)
     * @param locale The locale to use (defaults to system locale)
     * @return The appropriate localized name
     */
    fun getLocalizedDrawingName(
        drawing: DrawingUI,
        locale: Locale = Locale.getDefault()
    ): String {
        return if (locale.language == "en") {
            drawing.nameEn
        } else {
            drawing.name
        }
    }

    /**
     * Gets the localized name for a category based on the current system locale.
     *
     * @param category The category with both name (Spanish) and nameEn (English)
     * @param locale The locale to use (defaults to system locale)
     * @return The appropriate localized name
     */
    fun getLocalizedCategoryName(
        category: DrawingCategory,
        locale: Locale = Locale.getDefault()
    ): String {
        return if (locale.language == "en") {
            category.nameEn
        } else {
            category.name
        }
    }

    /**
     * Gets the localized display name for a painting by finding its corresponding drawing.
     *
     * @param paintingDrawingName The drawingName field from PaintingUI
     * @param allDrawings List of all available drawings
     * @param fallbackDisplayName Fallback if drawing not found
     * @param locale The locale to use (defaults to system locale)
     * @return The localized display name
     */
    fun getLocalizedPaintingDisplayName(
        paintingDrawingName: String,
        allDrawings: List<DrawingUI>,
        fallbackDisplayName: String,
        locale: Locale = Locale.getDefault()
    ): String {
        val drawing = allDrawings.find { it.name == paintingDrawingName }
        return drawing?.let { getLocalizedDrawingName(it, locale) } ?: fallbackDisplayName
    }
}
