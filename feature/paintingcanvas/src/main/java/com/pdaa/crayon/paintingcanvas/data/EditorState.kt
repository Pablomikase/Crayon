package com.pdaa.crayon.paintingcanvas.data

data class EditorState(
    val selectedTool : EditorTool? = null,
    //val drawingObjects: Stack<EditorObject> = Stack<EditorObject>(),
    val drawingObjects: List<EditorObject> = listOf<EditorObject>(),
    val currentDrawingPath: EditorObject.BrushPath? = null,
    val brushConfiguration: BrushConfiguration = BrushConfiguration(),
    val pathVersion: Long = 0L  // Used to trigger recomposition
)
