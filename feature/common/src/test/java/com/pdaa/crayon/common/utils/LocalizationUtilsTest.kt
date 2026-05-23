package com.pdaa.crayon.common.utils

import android.content.Context
import android.content.res.Resources
import com.pdaa.crayon.domain.sync.entity.DrawingCategory
import com.pdaa.crayon.entity.DrawingUI
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

class LocalizationUtilsTest {
    private lateinit var mockContext: Context
    private lateinit var mockResources: Resources

    @Before
    fun setup() {
        mockContext = mockk()
        mockResources = mockk()

        every { mockContext.resources } returns mockResources
        every { mockContext.packageName } returns "com.pdaa.crayon"

        // Mock Locale.getDefault() to return English for consistent test results
        mockkStatic(Locale::class)
        every { Locale.getDefault() } returns Locale.ENGLISH
    }

    @After
    fun tearDown() {
        unmockkStatic(Locale::class)
    }

    // ==================== getLocalizedDrawingName Tests ====================

    @Test
    fun `getLocalizedDrawingName returns app translation when resource exists`() {
        // Given
        val drawing =
            DrawingUI(
                id = "animals_horse",
                name = "Caballo",
                nameEn = "Horse",
                category = "animals",
            )

        every { mockResources.getIdentifier("drawing_animals_horse", "string", "com.pdaa.crayon") } returns 123
        every { mockContext.getString(123) } returns "Horse"

        // When
        val result = LocalizationUtils.getLocalizedDrawingName(mockContext, drawing)

        // Then
        assertEquals("Horse", result)
    }

    @Test
    fun `getLocalizedDrawingName falls back to backend nameEn when resource not found`() {
        // Given
        val drawing =
            DrawingUI(
                id = "unknown_drawing",
                name = "Desconocido",
                nameEn = "Unknown",
                category = "test",
            )

        every { mockResources.getIdentifier("drawing_unknown_drawing", "string", "com.pdaa.crayon") } returns 0

        // When
        val result = LocalizationUtils.getLocalizedDrawingName(mockContext, drawing)

        // Then
        assertEquals("Unknown", result) // English is default locale in tests
    }

    @Test
    fun `getLocalizedDrawingName falls back to backend name when nameEn is blank`() {
        // Given
        val drawing =
            DrawingUI(
                id = "unknown_drawing",
                name = "Desconocido",
                nameEn = "",
                category = "test",
            )

        every { mockResources.getIdentifier("drawing_unknown_drawing", "string", "com.pdaa.crayon") } returns 0

        // When
        val result = LocalizationUtils.getLocalizedDrawingName(mockContext, drawing)

        // Then
        assertEquals("Desconocido", result)
    }

    @Test
    fun `getLocalizedDrawingName capitalizes ID when both resource and backend text are empty`() {
        // Given
        val drawing =
            DrawingUI(
                id = "animals_horse",
                name = "",
                nameEn = "",
                category = "animals",
            )

        every { mockResources.getIdentifier("drawing_animals_horse", "string", "com.pdaa.crayon") } returns 0

        // When
        val result = LocalizationUtils.getLocalizedDrawingName(mockContext, drawing)

        // Then
        assertEquals("Horse", result) // Capitalized from ID
    }

    @Test
    fun `getLocalizedDrawingName replaces hyphens with underscores in resource lookup`() {
        // Given
        val drawing =
            DrawingUI(
                id = "animals-horse-head",
                name = "Cabeza de Caballo",
                nameEn = "Horse Head",
                category = "animals",
            )

        every { mockResources.getIdentifier("drawing_animals_horse_head", "string", "com.pdaa.crayon") } returns 456
        every { mockContext.getString(456) } returns "Horse Head"

        // When
        val result = LocalizationUtils.getLocalizedDrawingName(mockContext, drawing)

        // Then
        assertEquals("Horse Head", result)
    }

    // ==================== getLocalizedCategoryName Tests ====================

    @Test
    fun `getLocalizedCategoryName returns app translation when resource exists`() {
        // Given
        val categoryId = "animals"
        val category =
            DrawingCategory(
                id = "animals",
                name = "Animales",
                nameEn = "Animals",
                iconUrl = "",
            )

        every { mockResources.getIdentifier("category_animals", "string", "com.pdaa.crayon") } returns 789
        every { mockContext.getString(789) } returns "Animals"

        // When
        val result =
            LocalizationUtils.getLocalizedCategoryName(
                context = mockContext,
                categoryId = categoryId,
                backendCategory = category,
            )

        // Then
        assertEquals("Animals", result)
    }

    @Test
    fun `getLocalizedCategoryName falls back to backend nameEn when resource not found`() {
        // Given
        val categoryId = "unknown"
        val category =
            DrawingCategory(
                id = "unknown",
                name = "Desconocida",
                nameEn = "Unknown",
                iconUrl = "",
            )

        every { mockResources.getIdentifier("category_unknown", "string", "com.pdaa.crayon") } returns 0

        // When
        val result =
            LocalizationUtils.getLocalizedCategoryName(
                context = mockContext,
                categoryId = categoryId,
                backendCategory = category,
            )

        // Then
        assertEquals("Unknown", result)
    }

    @Test
    fun `getLocalizedCategoryName falls back to backend name when nameEn is blank`() {
        // Given
        val categoryId = "unknown"
        val category =
            DrawingCategory(
                id = "unknown",
                name = "Desconocida",
                nameEn = "",
                iconUrl = "",
            )

        every { mockResources.getIdentifier("category_unknown", "string", "com.pdaa.crayon") } returns 0

        // When
        val result =
            LocalizationUtils.getLocalizedCategoryName(
                context = mockContext,
                categoryId = categoryId,
                backendCategory = category,
            )

        // Then
        assertEquals("Desconocida", result)
    }

    @Test
    fun `getLocalizedCategoryName capitalizes ID when no backend category provided`() {
        // Given
        val categoryId = "unknown"

        every { mockResources.getIdentifier("category_unknown", "string", "com.pdaa.crayon") } returns 0

        // When
        val result =
            LocalizationUtils.getLocalizedCategoryName(
                context = mockContext,
                categoryId = categoryId,
                backendCategory = null,
            )

        // Then
        assertEquals("Unknown", result)
    }
}
