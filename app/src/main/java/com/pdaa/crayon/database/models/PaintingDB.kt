package com.pdaa.crayon.database.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pdaa.crayon.ui.models.PaintingUI

@Entity(tableName = "painting")
data class PaintingDB(
    @PrimaryKey
    val name: String,
    val width: Int,
    val height: Int,
    val isLandscape: Boolean
)

fun PaintingDB.asUIModel(): PaintingUI {
    return PaintingUI(
        name = this.name,
        width = this.width,
        height = this.height,
        isLandscape = this.isLandscape
    )
}
