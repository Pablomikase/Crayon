package com.pdaa.crayon.canvas.data

import java.util.Stack

data class EditorState(
    val selectedTool : EditorTool? = null,
    //val drawingObjects: Stack<EditorObject> = Stack<EditorObject>(),
    val drawingObjects: List<EditorObject> = listOf<EditorObject>(),
    val currentDrawingPath: EditorObject.BrushPath? = null,
    val brushConfiguration: BrushConfiguration = BrushConfiguration(),
)
