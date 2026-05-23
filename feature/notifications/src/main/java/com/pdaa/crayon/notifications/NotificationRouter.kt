package com.pdaa.crayon.notifications

import android.content.Context

/**
 * Parses FCM deep-link routes carried in `data.route` of incoming push messages
 * to a typed sealed [ParsedRoute] that the app module can translate into a
 * concrete NavKey or Intent.
 *
 * Route formats (kept stable across server + app):
 *   - `home`               → [ParsedRoute.Home]
 *   - `play_store`         → [ParsedRoute.PlayStore]
 *   - `drawing/{id}`       → [ParsedRoute.Drawing]
 *   - `category/{id}`      → [ParsedRoute.Category]
 *
 * If the route is null/blank or has an unknown prefix, returns null.
 *
 * Lives in `feature/notifications` so the module has no dependency on
 * `feature/common`'s NavKey types — the app module owns that mapping.
 */
object NotificationRouter {
    const val EXTRA_ROUTE = "crayon_route"

    fun parse(route: String?): ParsedRoute? {
        if (route.isNullOrBlank()) return null
        return when {
            route == "home" -> ParsedRoute.Home
            route == "play_store" -> ParsedRoute.PlayStore
            route.startsWith("drawing/") -> {
                val id = route.removePrefix("drawing/")
                if (id.isBlank()) null else ParsedRoute.Drawing(id)
            }
            route.startsWith("category/") -> {
                val id = route.removePrefix("category/")
                if (id.isBlank()) null else ParsedRoute.Category(id)
            }
            else -> null
        }
    }

    /**
     * Resolves a backend category id ("animals", "nature", …) to its locale-aware
     * display name by looking up `R.string.category_<id>`. Falls back to the raw
     * id if no string resource is defined for it.
     */
    fun localizedCategoryName(context: Context, categoryId: String): String {
        val resId =
            context.resources.getIdentifier(
                "category_$categoryId",
                "string",
                context.packageName,
            )
        return if (resId != 0) context.getString(resId) else categoryId
    }
}

sealed interface ParsedRoute {
    data object Home : ParsedRoute

    data object PlayStore : ParsedRoute

    data class Drawing(val drawingId: String) : ParsedRoute

    data class Category(val categoryId: String) : ParsedRoute
}
