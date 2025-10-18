package com.pdaa.crayon.canvas

import android.app.Activity
import android.graphics.Bitmap
import android.view.View
import androidx.compose.ui.geometry.Rect
import io.mockk.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class ScreenshotExtensionTest {

    private lateinit var mockView: View
    private lateinit var mockActivity: Activity

    @Before
    fun setup() {
        mockView = mockk(relaxed = true)
        mockActivity = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    //@Test
    fun `screenshot returns Error when exception occurs`() {
        // Given
        every { mockView.context } throws RuntimeException("Test exception")
        val bounds = Rect(0f, 0f, 100f, 100f)

        // When
        val result = mockView.screenshot(bounds)

        // Then
        assertTrue(result is ScreenshotImageResult.Error)
        assertEquals("Test exception", (result as ScreenshotImageResult.Error).exception.message)
    }

    //@Test
    fun `screenshot returns Success when no exception occurs`() {
        // Given
        every { mockView.context } returns mockActivity
        every { mockActivity.window } returns mockk(relaxed = true)
        every { mockView.draw(any()) } just Runs
        val bounds = Rect(0f, 0f, 100f, 100f)

        // When
        val result = mockView.screenshot(bounds)

        // Then
        assertTrue(result is ScreenshotImageResult.Success)
        assertNotNull((result as ScreenshotImageResult.Success).data)
    }
}

class SavingImageResultTest {

    @Test
    fun `SavingImageResult Success contains correct data`() {
        // Given
        val relativePath = "test_image.png"
        val width = 800
        val height = 600

        // When
        val result = SavingImageResult.Success(relativePath, width, height)

        // Then
        assertEquals(relativePath, result.relativePath)
        assertEquals(width, result.width)
        assertEquals(height, result.height)
    }

    @Test
    fun `SavingImageResult Error contains exception`() {
        // Given
        val exception = Exception("Test error")

        // When
        val result = SavingImageResult.Error(exception)

        // Then
        assertEquals(exception, result.error)
        assertEquals("Test error", result.error.message)
    }
}

class ScreenshotImageResultTest {

    @Test
    fun `ScreenshotImageResult Success contains bitmap data`() {
        // Given
        val mockBitmap = mockk<Bitmap>()

        // When
        val result = ScreenshotImageResult.Success(mockBitmap)

        // Then
        assertEquals(mockBitmap, result.data)
    }

    @Test
    fun `ScreenshotImageResult Error contains exception`() {
        // Given
        val exception = Exception("Screenshot failed")

        // When
        val result = ScreenshotImageResult.Error(exception)

        // Then
        assertEquals(exception, result.exception)
        assertEquals("Screenshot failed", result.exception.message)
    }
}
