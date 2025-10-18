package com.pdaa.crayon.entity


data class Drawing(
    val name: String,
    val sourceId: Int
)


fun Drawing.asUiModel(): DrawingUI {
    return DrawingUI(
        name = this.name,
        sourceId = this.sourceId,
        isSelected = false
    )
}