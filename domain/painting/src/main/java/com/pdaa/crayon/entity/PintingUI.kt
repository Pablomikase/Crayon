package com.pdaa.crayon.entity

data class PaintingUI(
    val id: String,                    // UUID
    val name: String,                  // Filename base
    val displayName: String = "",      // User-visible name
    val thumbnailPath: String = "",    // Path to thumbnail
    val width: Int,
    val height: Int,
    val isLandscape: Boolean,
    val drawingName: String,
    val path: String,                  // Full image path
    val version: Int = 1,              // Version number
    val createdAt: Long = System.currentTimeMillis(),  // Timestamp
    val aspectRatio: Float = 0.8f      // Aspect ratio for display (default 4:5 portrait)
)



