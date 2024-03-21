package com.pdaa.crayon.ui.models

import com.pdaa.crayon.database.models.PaintingDB

data class PaintingUI(
    var name: String,
    val width: Int,
    val height: Int,
    val isLandscape: Boolean,
    val drawingName: String,
    val path: String
)


fun PaintingUI.asDBModel(): PaintingDB {
    return PaintingDB(
        name = this.name,
        width = this.width,
        height = this.height,
        isLandscape = this.isLandscape,
        drawingName = this.drawingName,
        path = this.path
    )
}
