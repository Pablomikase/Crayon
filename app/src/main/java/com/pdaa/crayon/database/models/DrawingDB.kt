package com.pdaa.crayon.database.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingUI

@Entity(tableName = "drawing")
data class DrawingDB(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val sourceId: Int
)

fun DrawingDB.asUIModel(isSelected: Boolean = false): DrawingUI {
    return DrawingUI(
        name = this.name,
        sourceId = this.sourceId,
        isSelected = isSelected
    )
}

fun Drawing.asDBModel(): DrawingDB {
    return DrawingDB(
        name = this.name,
        sourceId = this.sourceId
    )
}
