package com.pdaa.crayon.paintingcanvas.data

import android.view.MotionEvent
import androidx.compose.ui.graphics.Color

sealed class EditorEvent {

    class ToolSelected(val tool: EditorTool) : EditorEvent()
    object UnselectTool : EditorEvent()
    object CloseEditor : EditorEvent()
    class BrushEvent(
        val event: MotionEvent
    ) : EditorEvent()

    class UpdateToolColor(
        val color: Color
    ) : EditorEvent()

    object Undo : EditorEvent()

    class AddText(
        val x: Float,
        val y: Float,
        val width: Int,
        val height: Int,
        val text: String,
        val color: Color? = null
    ) : EditorEvent()

    class UpdateToolThickness(
        val thickness: Float
    ): EditorEvent()

    /**
     * Log thickness change to analytics (called only when interaction ends)
     */
    class LogThicknessChange(
        val thickness: Float
    ): EditorEvent()

    /**
     * Toggle expansion state of a color category
     * @param categoryIndex Index of the category in the colorPalettes list
     */
    class ToggleColorCategory(
        val categoryIndex: Int
    ) : EditorEvent()

    object Redo : EditorEvent()

    class ToggleEraser(
        val isEnabled: Boolean
    ) : EditorEvent()

    class ToggleMirror(
        val isEnabled: Boolean
    ) : EditorEvent()
}