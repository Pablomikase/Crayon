package com.pdaa.crayon.database.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pdaa.crayon.domain.sync.entity.SyncStatus
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingUI

@Entity(
    tableName = "drawing",
    indices = [
        Index(value = ["drawingId"], unique = true),
        Index(value = ["category"]),
        Index(value = ["syncStatus"]),
    ],
)
data class DrawingDB(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val drawingId: String, // Unique identifier: "local_ardilla" or "animals_horse"
    val name: String,
    val nameEn: String = "",
    val sourceId: Int? = null, // Nullable for remote drawings
    val category: String,
    val difficulty: String = "easy",
    val tags: String = "", // JSON string ["tag1", "tag2"]
    val svgPath: String? = null, // Local file path for downloaded SVG
    val thumbnailPath: String? = null, // Local file path for downloaded thumbnail
    val svgUrl: String? = null, // Remote URL for SVG (for lazy download)
    val thumbnailUrl: String? = null, // Remote URL for thumbnail (displayed before download)
    val aspectRatio: String = "4:5",
    val width: Int = 1200,
    val height: Int = 1500,
    val fileSize: Int = 0,
    val premium: Boolean = false,
    val addedDate: String = "",
    val checksum: String? = null,
    val isLocal: Boolean = true,
    val syncStatus: String = "LOCAL_ONLY",
)

fun DrawingDB.asUIModel(isSelected: Boolean = false): DrawingUI {
    // Parse tags from JSON string to List
    val tagsList =
        if (tags.isNotEmpty() && tags != "[]") {
            tags
                .removeSurrounding("[", "]")
                .split(",")
                .map { it.trim().removeSurrounding("\"") }
        } else {
            emptyList()
        }

    return DrawingUI(
        id = this.drawingId,
        name = this.name,
        nameEn = this.nameEn,
        sourceId = this.sourceId,
        category = this.category,
        difficulty = this.difficulty,
        tags = tagsList,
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
        syncStatus = SyncStatus.valueOf(this.syncStatus),
        isSelected = isSelected,
    )
}

fun Drawing.asDBModel(): DrawingDB {
    // Convert tags list to JSON string
    val tagsString =
        if (tags.isEmpty()) {
            ""
        } else {
            "[" + tags.joinToString(",") { "\"$it\"" } + "]"
        }

    return DrawingDB(
        drawingId = this.id,
        name = this.name,
        nameEn = this.nameEn,
        sourceId = this.sourceId,
        category = this.category,
        difficulty = this.difficulty,
        tags = tagsString,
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
        syncStatus = this.syncStatus.name,
    )
}
