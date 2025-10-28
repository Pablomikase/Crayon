package com.pdaa.crayon.entity

data class DrawingUI(
    val name: String,
    val sourceId: Int,
    val isSelected: Boolean
)

fun DrawingUI.asDrawing(): Drawing {
    return Drawing(
        name = this.name,
        sourceId = this.sourceId
    )
}