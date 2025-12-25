package com.pdaa.crayon.entity

import com.pdaa.crayon.domain.sync.entity.SyncStatus

data class Drawing(
    val id: String,                    // Unique ID: "animals_horse" or "local_ardilla"
    val name: String,                  // Spanish name
    val nameEn: String = "",           // English name
    val sourceId: Int? = null,         // R.drawable.* for local, null for remote
    val category: String,              // "animals", "shapes"
    val difficulty: String = "easy",   // "easy", "medium", "hard"
    val tags: List<String> = emptyList(),
    val svgPath: String? = null,       // Local file path for downloaded SVG
    val thumbnailPath: String? = null, // Local file path for downloaded thumbnail
    val svgUrl: String? = null,        // Remote URL for SVG (for lazy download)
    val thumbnailUrl: String? = null,  // Remote URL for thumbnail (displayed immediately)
    val aspectRatio: String = "4:5",   // Always "4:5" for now
    val width: Int = 1200,
    val height: Int = 1500,
    val fileSize: Int = 0,
    val premium: Boolean = false,      // Ignored for now (all free)
    val addedDate: String = "",        // ISO date "2024-09-18"
    val checksum: String? = null,      // MD5 for remote drawings
    val isLocal: Boolean = false,      // true = hardcoded local, false = remote
    val syncStatus: SyncStatus = SyncStatus.NOT_SYNCED
)


fun Drawing.asUiModel(isSelected: Boolean = false): DrawingUI {
    return DrawingUI(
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
        syncStatus = this.syncStatus,
        isSelected = isSelected
    )
}