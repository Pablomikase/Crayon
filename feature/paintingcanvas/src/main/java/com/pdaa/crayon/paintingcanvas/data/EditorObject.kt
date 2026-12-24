package com.pdaa.crayon.paintingcanvas.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.pdaa.crayon.paintingcanvas.brush.BrushThickness

sealed class EditorObject {
    data class BrushPath(val path: Path, val brushConfiguration: BrushConfiguration) : EditorObject()

    /**
     * A brush stroke that is rendered both as drawn and mirrored across the
     * vertical axis at canvas-center. Stored as a single object so that undo
     * removes both halves as one unit, avoiding the confusing "half-erase"
     * that two separate BrushPath entries would produce.
     */
    data class MirroredBrushPath(val path: Path, val brushConfiguration: BrushConfiguration) : EditorObject()
}

/**
 * @param thickness Stroke width as a fraction of the canvas width (see [BrushThickness]).
 *   Renderers convert it to pixels with `thickness * canvasWidth`.
 */
data class BrushConfiguration(val color: Color = Color.Black, val thickness: Float = BrushThickness.DEFAULT)
