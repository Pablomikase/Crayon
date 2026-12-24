package com.pdaa.crayon.paintingcanvas.brush

import kotlin.math.ln
import kotlin.math.pow

/**
 * Brush thickness expressed as a fraction of the drawing canvas width.
 *
 * A fraction (instead of pixels) keeps a stroke the same size relative to the
 * drawing on every device, screen density and window size. Each renderer turns it
 * into pixels with its own width: `thickness * canvasWidth`.
 *
 * The slider maps its position (0..1) onto the range exponentially, so the thin
 * end gets about half of the slider travel and every step feels equally large.
 */
object BrushThickness {
    /** Thinnest stroke: 0.6% of the canvas width. */
    const val MIN = 0.006f

    /** Thickest stroke: 8% of the canvas width. */
    const val MAX = 0.08f

    /** Initial stroke, equivalent to the previous 20px default on a typical phone. */
    const val DEFAULT = 0.022f

    private val logRatio = ln(MAX / MIN)

    /** Thickness for a slider [position] between 0 (thin) and 1 (thick). */
    fun fromSliderPosition(position: Float): Float = MIN * (MAX / MIN).pow(position.coerceIn(0f, 1f))

    /** Slider position (0..1) that produces [thickness]. Inverse of [fromSliderPosition]. */
    fun toSliderPosition(thickness: Float): Float = ln(thickness.coerceIn(MIN, MAX) / MIN) / logRatio

    /** Stroke width in pixels for a canvas that is [canvasWidth] pixels wide. */
    fun toPixels(thickness: Float, canvasWidth: Float): Float = thickness * canvasWidth
}
