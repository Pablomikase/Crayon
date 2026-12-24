package com.pdaa.crayon.paintingcanvas.brush

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrushThicknessTest {

    @Test
    fun `thin end of the slider maps to the minimum fraction`() {
        assertEquals(0.006f, BrushThickness.fromSliderPosition(0f), TOLERANCE)
    }

    @Test
    fun `thick end of the slider maps to the maximum fraction`() {
        assertEquals(0.08f, BrushThickness.fromSliderPosition(1f), TOLERANCE)
    }

    @Test
    fun `middle of the slider is still thin`() {
        assertEquals(0.0219f, BrushThickness.fromSliderPosition(0.5f), 0.0005f)
    }

    @Test
    fun `thickness grows monotonically across the slider`() {
        var previous = BrushThickness.fromSliderPosition(0f)
        for (step in 1..100) {
            val current = BrushThickness.fromSliderPosition(step / 100f)
            assertTrue("thickness must grow at step $step", current > previous)
            previous = current
        }
    }

    @Test
    fun `positions outside the slider are clamped`() {
        assertEquals(BrushThickness.MIN, BrushThickness.fromSliderPosition(-0.5f), TOLERANCE)
        assertEquals(BrushThickness.MAX, BrushThickness.fromSliderPosition(1.5f), TOLERANCE)
    }

    @Test
    fun `fractions outside the range are clamped to the slider ends`() {
        assertEquals(0f, BrushThickness.toSliderPosition(0.0001f), TOLERANCE)
        assertEquals(1f, BrushThickness.toSliderPosition(0.5f), TOLERANCE)
    }

    @Test
    fun `slider position round-trips through the thickness`() {
        for (step in 0..20) {
            val position = step / 20f
            val roundTrip = BrushThickness.toSliderPosition(BrushThickness.fromSliderPosition(position))
            assertEquals(position, roundTrip, 0.0001f)
        }
    }

    @Test
    fun `default thickness sits at the middle of the slider`() {
        assertEquals(0.022f, BrushThickness.DEFAULT, TOLERANCE)
        assertEquals(0.5f, BrushThickness.toSliderPosition(BrushThickness.DEFAULT), 0.01f)
    }

    @Test
    fun `same thickness covers the same share of any canvas`() {
        val thickness = BrushThickness.MIN
        val phone = BrushThickness.toPixels(thickness, canvasWidth = 612f)
        val tablet = BrushThickness.toPixels(thickness, canvasWidth = 1152f)
        assertEquals(phone / 612f, tablet / 1152f, TOLERANCE)
        assertEquals(3.672f, phone, 0.001f)
    }

    @Test
    fun `exported stroke keeps the on-screen width ratio`() {
        // The export draws in UI canvas space and then scales the canvas to the bitmap,
        // so the effective bitmap width is the UI width multiplied by the scale once.
        val uiCanvasWidth = 918f
        val outputWidth = 1200f
        val thickness = BrushThickness.DEFAULT
        val uiPixels = BrushThickness.toPixels(thickness, uiCanvasWidth)
        val exportedPixels = uiPixels * (outputWidth / uiCanvasWidth)
        assertEquals(uiPixels / uiCanvasWidth, exportedPixels / outputWidth, TOLERANCE)
        assertEquals(BrushThickness.toPixels(thickness, outputWidth), exportedPixels, 0.001f)
    }

    private companion object {
        const val TOLERANCE = 0.00001f
    }
}
