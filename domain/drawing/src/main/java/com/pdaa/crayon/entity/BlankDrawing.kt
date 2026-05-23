package com.pdaa.crayon.entity

object BlankDrawing {
    const val ID = "blank_canvas"
    const val CATEGORY = "blank"

    fun create(): Drawing = Drawing(
        id = ID,
        name = "",
        nameEn = "",
        sourceId = null,
        svgPath = null,
        category = CATEGORY,
        isLocal = true,
        addedDate = "",
    )
}
