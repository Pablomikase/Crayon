package com.pdaa.crayon.common.utils

/**
 * Standard aspect ratios and canvas dimensions for the Crayon app.
 *
 * All new paintings will use the PORTRAIT_4_5 aspect ratio (4:5 = 0.8)
 * to provide consistent dimensions optimized for:
 * - Portrait orientation with horizontal flexibility
 * - Pinterest-style grids (LazyVerticalStaggeredGrid)
 * - Social media compatibility (Instagram 4:5 posts)
 */
object AspectRatioConstants {
    /**
     * Standard aspect ratio for all new paintings: 4:5 (portrait)
     * Width is 80% of height, providing more vertical space while allowing
     * horizontal content to fit comfortably.
     */
    const val PORTRAIT_4_5 = 4f / 5f  // = 0.8

    // Additional predefined aspect ratios for dynamic staggered grid display
    const val SQUARE_1_1 = 1.0f        // 1:1 Square (Instagram compatible)
    const val PORTRAIT_3_4 = 0.75f     // 3:4 Portrait (classic photo)
    const val LANDSCAPE_16_9 = 1.78f   // 16:9 Landscape (widescreen)
    const val PORTRAIT_2_3 = 0.67f     // 2:3 Portrait (classic print)
    const val LANDSCAPE_4_3 = 1.33f    // 4:3 Landscape (classic screen)
    const val LANDSCAPE_3_2 = 1.5f     // 3:2 Landscape (DSLR photo)

    /**
     * Standard canvas width for rendering bitmaps.
     * Balances image quality with memory usage.
     */
    const val CANVAS_WIDTH_STANDARD = 1200

    /**
     * Standard canvas height for rendering bitmaps.
     * Results in 1200×1500 px images (4:5 aspect ratio).
     */
    const val CANVAS_HEIGHT_STANDARD = 1500

    /**
     * High quality canvas width for export/print scenarios.
     * Use sparingly to avoid memory issues on older devices.
     */
    const val CANVAS_WIDTH_HIGH_QUALITY = 1600

    /**
     * High quality canvas height for export/print scenarios.
     * Results in 1600×2000 px images (4:5 aspect ratio).
     */
    const val CANVAS_HEIGHT_HIGH_QUALITY = 2000

    /**
     * Calculates the aspect ratio from width and height.
     * Used for existing paintings that don't have a predefined aspect ratio.
     *
     * @param width Image width in pixels
     * @param height Image height in pixels
     * @return Aspect ratio as width/height, or 1.0 if height is 0
     */
    fun calculateAspectRatio(width: Int, height: Int): Float {
        return if (height > 0) width.toFloat() / height.toFloat() else 1f
    }

    /**
     * Gets the canvas width for a given height maintaining the 4:5 aspect ratio.
     *
     * @param height Desired canvas height
     * @return Calculated width to maintain 4:5 ratio
     */
    fun getWidthForHeight(height: Int): Int {
        return (height * PORTRAIT_4_5).toInt()
    }

    /**
     * Gets the canvas height for a given width maintaining the 4:5 aspect ratio.
     *
     * @param width Desired canvas width
     * @return Calculated height to maintain 4:5 ratio
     */
    fun getHeightForWidth(width: Int): Int {
        return (width / PORTRAIT_4_5).toInt()
    }
}
