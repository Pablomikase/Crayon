package com.pdaa.crayon.database.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pdaa.crayon.entity.PaintingUI

@Entity(tableName = "painting")
data class PaintingDB(
    @PrimaryKey
    val name: String,
    val width: Int,
    val height: Int,
    val isLandscape: Boolean,
    val drawingName :String,
    val path: String
)

fun PaintingDB.asUIModel(): PaintingUI {
    return PaintingUI(
        name = this.name,
        width = this.width,
        height = this.height,
        isLandscape = this.isLandscape,
        drawingName = this.drawingName,
        path = this.path
    )
}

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
