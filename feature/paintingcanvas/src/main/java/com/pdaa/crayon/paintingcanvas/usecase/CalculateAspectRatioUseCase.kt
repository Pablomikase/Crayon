package com.pdaa.crayon.paintingcanvas.usecase

import androidx.compose.ui.graphics.Path

/**
 * Use case for calculating optimal aspect ratio based on stroke bounding box.
 * Maps the actual ratio to the closest predefined ratio for consistent grid display.
 */
class CalculateAspectRatioUseCase {

    companion object {
        /**
         * Predefined aspect ratios available for paintings.
         * These ratios ensure consistent visual appearance in the staggered grid.
         */
        private val PREDEFINED_RATIOS = listOf(
            1.0f,    // 1:1 Square
            0.8f,    // 4:5 Portrait (Instagram/Pinterest compatible)
            0.75f,   // 3:4 Portrait
            1.78f,   // 16:9 Landscape (widescreen)
            0.67f,   // 2:3 Portrait (classic photo)
            1.33f,   // 4:3 Landscape (classic screen)
            1.5f     // 3:2 Landscape (DSLR photo)
        )

        /**
         * Default aspect ratio used when coverage is too low or no paths exist
         */
        private const val DEFAULT_RATIO = 0.8f  // 4:5 portrait

        /**
         * Minimum coverage threshold (5% of canvas).
         * If strokes cover less than this, use default ratio.
         */
        private const val COVERAGE_THRESHOLD = 0.05f
    }

    /**
     * Calculates aspect ratio based on bounding box of all drawn paths.
     *
     * Algorithm:
     * 1. Calculate bounding box containing all stroke points
     * 2. Calculate coverage percentage relative to canvas
     * 3. If coverage < threshold, return default (sparse drawing)
     * 4. Otherwise, find closest predefined ratio to actual ratio
     *
     * @param paths List of drawn paths (brush strokes)
     * @param canvasWidth UI canvas width in pixels
     * @param canvasHeight UI canvas height in pixels
     * @return Closest predefined aspect ratio
     */
    fun calculate(
        paths: List<Path>,
        canvasWidth: Int,
        canvasHeight: Int
    ): Float {
        // No paths drawn - use default
        if (paths.isEmpty()) return DEFAULT_RATIO

        // Calculate bounding box of all strokes
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = Float.MIN_VALUE
        var maxY = Float.MIN_VALUE

        paths.forEach { path ->
            val bounds = path.getBounds()
            minX = minOf(minX, bounds.left)
            minY = minOf(minY, bounds.top)
            maxX = maxOf(maxX, bounds.right)
            maxY = maxOf(maxY, bounds.bottom)
        }

        // Calculate dimensions and coverage
        val boundingWidth = maxX - minX
        val boundingHeight = maxY - minY
        val canvasArea = canvasWidth * canvasHeight
        val coverage = (boundingWidth * boundingHeight) / canvasArea

        // If coverage too low, drawing is too sparse - use default
        if (coverage < COVERAGE_THRESHOLD) return DEFAULT_RATIO

        // Calculate actual ratio and find closest predefined ratio
        val actualRatio = boundingWidth / boundingHeight

        return PREDEFINED_RATIOS.minByOrNull { ratio ->
            kotlin.math.abs(ratio - actualRatio)
        } ?: DEFAULT_RATIO
    }
}
