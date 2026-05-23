package com.pdaa.crayon.common.utils

import android.annotation.SuppressLint
import android.content.Context
import com.pdaa.crayon.domain.sync.entity.DrawingCategory
import com.pdaa.crayon.entity.DrawingUI
import java.util.Locale

/**
 * Utilities for handling localization in the app.
 *
 * Strategy: App-managed translations take priority over backend-provided text.
 * 1. Try to find string resource in the app (values/values-es/etc.)
 * 2. Fallback to backend text (nameEn or name based on locale)
 * 3. Final fallback: capitalize the ID
 */
object LocalizationUtils {
    /**
     * Gets localized drawing name using string resources with backend fallback.
     *
     * @param context Android context for string resource access
     * @param drawing DrawingUI with id, name (Spanish), nameEn (English)
     * @return Localized drawing name
     */
    @SuppressLint("DiscouragedApi")
    fun getLocalizedDrawingName(context: Context, drawing: DrawingUI): String {
        // 1. Try app-managed translation using direct ID mapping
        // Replace hyphens with underscores for resource naming (animals-horse -> animals_horse)
        val resourceName = "drawing_${drawing.id.replace("-", "_")}"
        val resourceId =
            context.resources.getIdentifier(
                resourceName,
                "string",
                context.packageName,
            )

        if (resourceId != 0) {
            return context.getString(resourceId)
        }

        // 2. Fallback to backend text (locale-aware)
        val locale = Locale.getDefault()
        return if (locale.language == "en" && drawing.nameEn.isNotBlank()) {
            drawing.nameEn
        } else if (drawing.name.isNotBlank()) {
            drawing.name
        } else {
            // 3. Final fallback: extract readable name from ID
            drawing.id
                .split("_")
                .lastOrNull()
                ?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
                ?: drawing.id
        }
    }

    /**
     * Gets localized category name using string resources with backend fallback.
     *
     * @param context Android context for string resource access
     * @param categoryId Category identifier (e.g., "animals", "shapes")
     * @param backendCategory Optional backend category entity with name/nameEn
     * @return Localized category name
     */
    @SuppressLint("DiscouragedApi")
    fun getLocalizedCategoryName(
        context: Context,
        categoryId: String,
        backendCategory: DrawingCategory? = null,
    ): String {
        // 1. Try app translation
        val resourceName = "category_$categoryId"
        val resourceId =
            context.resources.getIdentifier(
                resourceName,
                "string",
                context.packageName,
            )

        if (resourceId != 0) {
            return context.getString(resourceId)
        }

        // 2. Fallback to backend if available
        if (backendCategory != null) {
            val locale = Locale.getDefault()
            return if (locale.language == "en" && backendCategory.nameEn.isNotBlank()) {
                backendCategory.nameEn
            } else if (backendCategory.name.isNotBlank()) {
                backendCategory.name
            } else {
                categoryId.replaceFirstChar {
                    if (it.isLowerCase()) {
                        it.titlecase(
                            Locale.getDefault(),
                        )
                    } else {
                        it.toString()
                    }
                }
            }
        }

        // 3. Final fallback: capitalize ID
        return categoryId.replaceFirstChar {
            if (it.isLowerCase()) {
                it.titlecase(
                    Locale.getDefault(),
                )
            } else {
                it.toString()
            }
        }
    }
}
