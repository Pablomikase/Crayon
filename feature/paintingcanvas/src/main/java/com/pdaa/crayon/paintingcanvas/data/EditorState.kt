package com.pdaa.crayon.paintingcanvas.data

import com.pdaa.crayon.common.utils.ColorPaletteCategory
import com.pdaa.crayon.common.utils.ColorPalettes

data class EditorState(
    val selectedTool: EditorTool? = null,
    // val drawingObjects: Stack<EditorObject> = Stack<EditorObject>(),
    val drawingObjects: List<EditorObject> = listOf<EditorObject>(),
    val currentDrawingPath: EditorObject.BrushPath? = null,
    val brushConfiguration: BrushConfiguration = BrushConfiguration(),
    val pathVersion: Long = 0L, // Used to trigger recomposition
    val colorPalettes: List<ColorPaletteCategory> = ColorPalettes.getAllCategories(),
    val redoStack: List<EditorObject> = listOf(),
    val isEraserMode: Boolean = false,
    val isMirrorMode: Boolean = false,
)
