package com.pdaa.crayon.paintingcanvas.data

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.graphics.vector.ImageVector

sealed class EditorTool(@StringRes val description: Int, val icon: ImageVector) {
    class Brush :
        EditorTool(
            description = com.pdaa.crayon.ui.common.R.string.brush_label,
            icon = Icons.Default.Create,
        )

    class Eraser :
        EditorTool(
            description = com.pdaa.crayon.ui.common.R.string.eraser_label,
            icon = Icons.Default.Edit, // Using Edit icon as placeholder
        )
}
