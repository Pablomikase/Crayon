package com.pdaa.crayon.common.utils

import androidx.annotation.DrawableRes
import com.pdaa.crayon.ui.common.R

/**
 * Single source of truth for category identity. A category is represented by a drawing
 * from the catalog instead of an emoji.
 *
 * Only categories whose drawings ship inside the app have a bundled cover. The rest are
 * downloaded, so their cover is the remote icon of the manifest (see CategoryCover).
 */
object CategoryCovers {
    /**
     * @param categoryId The category identifier (e.g., "animals"), case-insensitive.
     * @return The bundled cover drawable, or null when the category has none.
     */
    @DrawableRes
    fun bundledCoverFor(categoryId: String): Int? = when (categoryId.lowercase()) {
        "animals" -> R.drawable.category_cover_animals
        else -> null
    }
}
