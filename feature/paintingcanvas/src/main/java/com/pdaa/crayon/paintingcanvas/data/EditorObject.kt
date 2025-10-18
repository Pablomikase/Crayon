package com.pdaa.crayon.paintingcanvas.data


import androidx.compose.runtime.MutableState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

sealed class EditorObject {

    data class BrushPath(
        val path: MutableState<Path>,
        val brushConfiguration: BrushConfiguration
    ) : EditorObject()

}

data class BrushConfiguration(
    val color: Color = Color.Black,
    val thickness: Float = 20F
)