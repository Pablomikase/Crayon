package com.pdaa.crayon.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoryDTO(
    @SerialName("id")
    val id: String,                      // "animals", "shapes", etc.

    @SerialName("name")
    val name: String,                    // "Animales", "Formas", etc.

    @SerialName("name_en")
    val nameEn: String,                  // "Animals", "Shapes", etc.

    @SerialName("icon_url")
    val iconUrl: String                  // URL to category icon
)
