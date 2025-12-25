package com.pdaa.crayon.entity

import com.pdaa.crayon.domain.sync.entity.SyncStatus

data class DrawingUI(
    val id: String,
    val name: String,
    val nameEn: String = "",
    val sourceId: Int? = null,
    val category: String,
    val difficulty: String = "easy",
    val tags: List<String> = emptyList(),
    val svgPath: String? = null,       // Local file path for downloaded SVG
    val thumbnailPath: String? = null, // Local file path for downloaded thumbnail
    val svgUrl: String? = null,        // Remote URL for SVG (for lazy download)
    val thumbnailUrl: String? = null,  // Remote URL for thumbnail (displayed immediately)
    val aspectRatio: String = "4:5",
    val width: Int = 1200,
    val height: Int = 1500,
    val fileSize: Int = 0,
    val premium: Boolean = false,
    val addedDate: String = "",
    val checksum: String? = null,
    val isLocal: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.NOT_SYNCED,
    val isSelected: Boolean = false
)

fun DrawingUI.asDrawing(): Drawing {
    return Drawing(
        id = this.id,
        name = this.name,
        nameEn = this.nameEn,
        sourceId = this.sourceId,
        category = this.category,
        difficulty = this.difficulty,
        tags = this.tags,
        svgPath = this.svgPath,
        thumbnailPath = this.thumbnailPath,
        svgUrl = this.svgUrl,
        thumbnailUrl = this.thumbnailUrl,
        aspectRatio = this.aspectRatio,
        width = this.width,
        height = this.height,
        fileSize = this.fileSize,
        premium = this.premium,
        addedDate = this.addedDate,
        checksum = this.checksum,
        isLocal = this.isLocal,
        syncStatus = this.syncStatus
    )
}