package com.pdaa.crayon.common.utils

import com.pdaa.crayon.domain.sync.entity.DrawingCategory
import com.pdaa.crayon.entity.DrawingUI
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class LocalizationUtilsTest {

    @Test
    fun `getLocalizedDrawingName returns English name when locale is English`() {
        // Given
        val drawing = DrawingUI(
            id = "star",
            name = "Estrella",
            nameEn = "Star",
            category = "shapes"
        )
        val englishLocale = Locale.ENGLISH

        // When
        val result = LocalizationUtils.getLocalizedDrawingName(drawing, englishLocale)

        // Then
        assertEquals("Star", result)
    }

    @Test
    fun `getLocalizedDrawingName returns Spanish name when locale is Spanish`() {
        // Given
        val drawing = DrawingUI(
            id = "star",
            name = "Estrella",
            nameEn = "Star",
            category = "shapes"
        )
        val spanishLocale = Locale("es")

        // When
        val result = LocalizationUtils.getLocalizedDrawingName(drawing, spanishLocale)

        // Then
        assertEquals("Estrella", result)
    }

    @Test
    fun `getLocalizedDrawingName returns Spanish name for non-English locale`() {
        // Given
        val drawing = DrawingUI(
            id = "star",
            name = "Estrella",
            nameEn = "Star",
            category = "shapes"
        )
        val frenchLocale = Locale.FRENCH

        // When
        val result = LocalizationUtils.getLocalizedDrawingName(drawing, frenchLocale)

        // Then
        assertEquals("Estrella", result)
    }

    @Test
    fun `getLocalizedCategoryName returns English name when locale is English`() {
        // Given
        val category = DrawingCategory(
            id = "animals",
            name = "Animales",
            nameEn = "Animals",
            iconUrl = ""
        )
        val englishLocale = Locale.ENGLISH

        // When
        val result = LocalizationUtils.getLocalizedCategoryName(category, englishLocale)

        // Then
        assertEquals("Animals", result)
    }

    @Test
    fun `getLocalizedCategoryName returns Spanish name when locale is Spanish`() {
        // Given
        val category = DrawingCategory(
            id = "animals",
            name = "Animales",
            nameEn = "Animals",
            iconUrl = ""
        )
        val spanishLocale = Locale("es")

        // When
        val result = LocalizationUtils.getLocalizedCategoryName(category, spanishLocale)

        // Then
        assertEquals("Animales", result)
    }

    @Test
    fun `getLocalizedPaintingDisplayName returns English name when drawing found and locale is English`() {
        // Given
        val allDrawings = listOf(
            DrawingUI(
                id = "star",
                name = "Estrella",
                nameEn = "Star",
                category = "shapes"
            ),
            DrawingUI(
                id = "circle",
                name = "Círculo",
                nameEn = "Circle",
                category = "shapes"
            )
        )
        val englishLocale = Locale.ENGLISH

        // When
        val result = LocalizationUtils.getLocalizedPaintingDisplayName(
            paintingDrawingName = "Estrella",
            allDrawings = allDrawings,
            fallbackDisplayName = "Unknown",
            locale = englishLocale
        )

        // Then
        assertEquals("Star", result)
    }

    @Test
    fun `getLocalizedPaintingDisplayName returns fallback when drawing not found`() {
        // Given
        val allDrawings = listOf(
            DrawingUI(
                id = "star",
                name = "Estrella",
                nameEn = "Star",
                category = "shapes"
            )
        )
        val englishLocale = Locale.ENGLISH

        // When
        val result = LocalizationUtils.getLocalizedPaintingDisplayName(
            paintingDrawingName = "Unknown Drawing",
            allDrawings = allDrawings,
            fallbackDisplayName = "My Painting",
            locale = englishLocale
        )

        // Then
        assertEquals("My Painting", result)
    }

    @Test
    fun `getLocalizedPaintingDisplayName returns Spanish name when drawing found and locale is Spanish`() {
        // Given
        val allDrawings = listOf(
            DrawingUI(
                id = "star",
                name = "Estrella",
                nameEn = "Star",
                category = "shapes"
            )
        )
        val spanishLocale = Locale("es")

        // When
        val result = LocalizationUtils.getLocalizedPaintingDisplayName(
            paintingDrawingName = "Estrella",
            allDrawings = allDrawings,
            fallbackDisplayName = "Unknown",
            locale = spanishLocale
        )

        // Then
        assertEquals("Estrella", result)
    }
}
