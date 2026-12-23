package com.pdaa.crayon.paintingcanvas.paintcreator.toolbar

import org.junit.Assert.assertEquals
import org.junit.Test

class SliderPositionTest {

    private val density = 2f
    private val width = 400f

    @Test
    fun `touch at the left edge is the thin end`() {
        assertEquals(0f, sliderPositionAt(x = 0f, width = width, density = density), 0f)
    }

    @Test
    fun `touch at the right edge is the thick end`() {
        assertEquals(1f, sliderPositionAt(x = width, width = width, density = density), 0f)
    }

    @Test
    fun `touch at the center is the middle of the slider`() {
        assertEquals(0.5f, sliderPositionAt(x = width / 2f, width = width, density = density), 0.0001f)
    }
}
