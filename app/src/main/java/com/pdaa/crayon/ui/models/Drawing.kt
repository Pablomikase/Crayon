package com.pdaa.crayon.ui.models

import java.io.Serializable


data class Drawing(
    val name: String,
    val sourceId:Int,
):Serializable


fun Drawing.asUiModel():DrawingUI{
    return DrawingUI(
        name = this.name,
        sourceId = this.sourceId,
        isSelected = false
    )
}