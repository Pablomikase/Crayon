package com.pdaa.crayon.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DrawingDTO(
    @SerialName("id")
    val id: String,                      // "animals_horse"

    @SerialName("name")
    val name: String,                    // "Caballo"

    @SerialName("name_en")
    val nameEn: String,                  // "Horse"

    @SerialName("category")
    val category: String,                // "animals"

    @SerialName("difficulty")
    val difficulty: String = "easy",     // "easy", "medium", "hard"

    @SerialName("tags")
    val tags: List<String> = emptyList(),

    @SerialName("svg_url")
    val svgUrl: String,                  // Relative path or full URL

    @SerialName("thumbnail_url")
    val thumbnailUrl: String,            // Relative path or full URL

    @SerialName("aspect_ratio")
    val aspectRatio: String = "4:5",     // "4:5", "16:9", etc.

    @SerialName("dimensions")
    val dimensions: DimensionsDTO,       // Width and height

    @SerialName("size")
    val fileSize: Int = 0,               // Size in bytes

    @SerialName("premium")
    val premium: Boolean = false,

    @SerialName("added_date")
    val addedDate: String = "",          // ISO 8601 format

    @SerialName("checksum")
    val checksum: String                 // MD5 hash
)

@Serializable
data class DimensionsDTO(
    @SerialName("width")
    val width: Int = 1200,

    @SerialName("height")
    val height: Int = 1500
)
