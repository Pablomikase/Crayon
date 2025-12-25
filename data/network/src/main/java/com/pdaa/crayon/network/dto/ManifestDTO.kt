package com.pdaa.crayon.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ManifestDTO(
    @SerialName("version")
    val version: Int,                    // Current manifest version (e.g., 14)

    @SerialName("last_updated")
    val lastUpdated: String,             // ISO 8601 timestamp

    @SerialName("min_app_version")
    val minAppVersion: String,           // Minimum app version required (e.g., "1.0.0")

    @SerialName("categories")
    val categories: List<CategoryDTO>,   // List of drawing categories (metadata only)

    @SerialName("drawings")
    val drawings: List<DrawingDTO>       // Flat list of all available drawings
)
