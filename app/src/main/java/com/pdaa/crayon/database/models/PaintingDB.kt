package com.pdaa.crayon.database.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.pdaa.crayon.common.utils.AspectRatioConstants
import com.pdaa.crayon.entity.PaintingUI

@Entity(
    tableName = "painting",
    indices = [
        Index(value = ["drawingName"]),
        Index(value = ["createdAt"]),
        Index(value = ["version"]),
        Index(value = ["parentId"]),
        Index(value = ["isDeleted"])
    ]
)
data class PaintingDB(
    @PrimaryKey
    val id: String,                      // UUID
    val name: String,                    // Filename base (UUID)
    val displayName: String = "",        // User-visible name
    val thumbnailPath: String = "",      // thumb_UUID.png
    val fullImagePath: String,           // painting_UUID.png (replaces 'path')
    val vectorDataPath: String? = null,  // vector_UUID.json (editable)
    val version: Int = 1,                // Version number
    val parentId: String? = null,        // Parent painting ID (for versions)
    val width: Int,
    val height: Int,
    val aspectRatio: Float? = null,      // Aspect ratio for staggered grid display
    val fileSize: Long = 0,              // For storage management
    val isLandscape: Boolean,
    val drawingName: String,
    val createdAt: Long,                 // Timestamp when created
    val modifiedAt: Long = 0,            // Timestamp when modified
    val syncStatus: String = "LOCAL_ONLY", // LOCAL_ONLY, SYNCED, PENDING
    val cloudUrl: String? = null,        // Firebase URL (premium)
    val isDeleted: Boolean = false,      // Soft delete
    val deletedAt: Long? = null
)

fun PaintingDB.asUIModel(): PaintingUI {
    return PaintingUI(
        id = this.id,
        name = this.name,
        displayName = this.displayName,
        thumbnailPath = this.thumbnailPath,
        width = this.width,
        height = this.height,
        isLandscape = this.isLandscape,
        drawingName = this.drawingName,
        path = this.fullImagePath,
        version = this.version,
        createdAt = this.createdAt,
        aspectRatio = this.aspectRatio ?: AspectRatioConstants.PORTRAIT_4_5
    )
}

fun PaintingUI.asDBModel(): PaintingDB {
    return PaintingDB(
        id = this.id,
        name = this.name,
        displayName = this.displayName,
        thumbnailPath = this.thumbnailPath,
        fullImagePath = this.path,
        width = this.width,
        height = this.height,
        aspectRatio = this.aspectRatio,
        isLandscape = this.isLandscape,
        drawingName = this.drawingName,
        createdAt = this.createdAt,
        version = this.version
    )
}
