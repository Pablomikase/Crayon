package com.pdaa.crayon.network.mappers

import com.pdaa.crayon.domain.sync.entity.Dimensions
import com.pdaa.crayon.domain.sync.entity.DrawingCategory
import com.pdaa.crayon.domain.sync.entity.DrawingManifest
import com.pdaa.crayon.domain.sync.entity.RemoteDrawing
import com.pdaa.crayon.network.dto.CategoryDTO
import com.pdaa.crayon.network.dto.DrawingDTO
import com.pdaa.crayon.network.dto.ManifestDTO

/**
 * Converts DrawingDTO to domain RemoteDrawing entity.
 * Handles URL normalization (adds base URL if needed).
 */
fun DrawingDTO.toDomain(baseUrl: String = "https://crayon-3a0e7.web.app"): RemoteDrawing {
    return RemoteDrawing(
        id = this.id,
        name = this.name,
        nameEn = this.nameEn,
        category = this.category,
        difficulty = this.difficulty,
        tags = this.tags,
        svgUrl = normalizeUrl(this.svgUrl, baseUrl),
        thumbnailUrl = normalizeUrl(this.thumbnailUrl, baseUrl),
        aspectRatio = this.aspectRatio,
        dimensions = Dimensions(
            width = this.dimensions.width,
            height = this.dimensions.height
        ),
        fileSize = this.fileSize,
        premium = this.premium,
        addedDate = this.addedDate,
        checksum = this.checksum
    )
}

/**
 * Converts CategoryDTO to domain DrawingCategory entity.
 */
fun CategoryDTO.toDomain(baseUrl: String = "https://crayon-3a0e7.web.app"): DrawingCategory {
    return DrawingCategory(
        id = this.id,
        name = this.name,
        nameEn = this.nameEn,
        iconUrl = normalizeUrl(this.iconUrl, baseUrl)
    )
}

/**
 * Converts ManifestDTO to domain DrawingManifest entity.
 */
fun ManifestDTO.toDomain(baseUrl: String = "https://crayon-3a0e7.web.app"): DrawingManifest {
    return DrawingManifest(
        version = this.version,
        lastUpdated = this.lastUpdated,
        minAppVersion = this.minAppVersion,
        categories = this.categories.map { it.toDomain(baseUrl) },
        drawings = this.drawings.map { it.toDomain(baseUrl) }
    )
}

/**
 * Normalizes a URL by adding the base URL if it's a relative path.
 * If the URL already starts with http:// or https://, returns it unchanged.
 */
private fun normalizeUrl(url: String, baseUrl: String): String {
    return when {
        url.startsWith("http://") || url.startsWith("https://") -> url
        url.startsWith("/") -> "$baseUrl$url"
        else -> "$baseUrl/$url"
    }
}
