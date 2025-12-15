package com.pdaa.crayon.common.utils

import androidx.compose.ui.graphics.Color

/**
 * Constants for canvas rendering and display in the Crayon app.
 *
 * These constants ensure consistent behavior across all painting and drawing features.
 */
object CanvasConstants {
    /**
     * Background color for all canvas rendering and display.
     *
     * This color is used for:
     * - Bitmap rendering (background layer under all drawings)
     * - Canvas display during editing (PaintCreator)
     * - Eraser tool color (creates "transparent" effect by painting with background color)
     * - Painting detail view backgrounds
     * - Painting card backgrounds in gallery
     *
     * IMPORTANT: Changing this color will affect:
     * - New paintings being created (bitmap background)
     * - How existing paintings are displayed
     * - Eraser behavior (it paints with this color)
     *
     * Note: This is Pure White (0xFFFFFFFF) to ensure:
     * - Consistent appearance in light and dark themes
     * - Proper eraser functionality (erasing to white, not transparent)
     * - Child-friendly bright canvas that works well with colorful drawings
     */
    val CANVAS_BACKGROUND_COLOR = Color.White
}
