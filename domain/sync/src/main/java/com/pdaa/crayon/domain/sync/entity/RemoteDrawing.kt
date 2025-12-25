package com.pdaa.crayon.domain.sync.entity

data class RemoteDrawing(
    val id: String,                  // "animals_horse"
    val name: String,                // "Caballo"
    val nameEn: String,              // "Horse"
    val category: String,            // "animals"
    val difficulty: String,          // "medium"
    val tags: List<String>,
    val svgUrl: String,              // Full URL
    val thumbnailUrl: String,        // Full URL
    val aspectRatio: String,         // "4:5"
    val dimensions: Dimensions,
    val fileSize: Int,
    val premium: Boolean,
    val addedDate: String,           // "2024-09-18"
    val checksum: String             // MD5 hash
)

data class Dimensions(
    val width: Int,
    val height: Int
)
