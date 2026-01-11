package com.pdaa.crayon.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pdaa.crayon.common.components.ImageErrorBadge
import com.pdaa.crayon.common.components.ImageLoadingIndicator
import com.pdaa.crayon.common.utils.LocalizationUtils
import com.pdaa.crayon.entity.DrawingUI
import java.io.File

/**
 * Reusable thumbnail component for drawings with 4-tier fallback:
 * 1. sourceId (local R.drawable)
 * 2. thumbnailUrl (remote URL, display immediately)
 * 3. thumbnailPath (downloaded file cache)
 * 4. emoji placeholder
 *
 * Follows DrawingCell pattern with loading/error states.
 */
@Composable
fun DrawingThumbnail(
    drawing: DrawingUI,
    modifier: Modifier = Modifier,
    showErrorBadge: Boolean = true
) {
    var imageLoadError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    // Localized drawing name for accessibility
    val context = LocalContext.current
    val localizedName = remember(drawing.id) {
        LocalizationUtils.getLocalizedDrawingName(context, drawing)
    }

    Box(modifier = modifier) {
        // 4-tier fallback strategy
        val sourceId = drawing.sourceId
        val thumbnailUrl = drawing.thumbnailUrl
        val thumbnailPath = drawing.thumbnailPath

        when {
            sourceId != null -> {
                // Tier 1: Local drawable resource
                Image(
                    modifier = Modifier.fillMaxSize(),
                    painter = painterResource(id = sourceId),
                    contentDescription = localizedName,
                    contentScale = ContentScale.Crop
                )
            }

            thumbnailUrl != null -> {
                // Tier 2: Remote URL (show with loading state)
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Loading indicator overlay
                    ImageLoadingIndicator(
                        modifier = Modifier.fillMaxSize(),
                        isLoading = isLoading
                    )

                    // Emoji placeholder while loading
                    Text(
                        text = getCategoryEmoji(drawing.category),
                        style = MaterialTheme.typography.displayMedium,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    // AsyncImage overlays placeholder when loaded
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(thumbnailUrl)
                            .crossfade(true)
                            .listener(
                                onStart = { isLoading = true },
                                onSuccess = { _, _ ->
                                    isLoading = false
                                    imageLoadError = false
                                },
                                onError = { _, _ ->
                                    isLoading = false
                                    imageLoadError = true
                                }
                            )
                            .build(),
                        contentDescription = localizedName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            thumbnailPath != null -> {
                // Tier 3: Downloaded file from cache
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Loading indicator
                    ImageLoadingIndicator(
                        modifier = Modifier.fillMaxSize(),
                        isLoading = isLoading
                    )

                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(File(thumbnailPath))
                            .crossfade(true)
                            .listener(
                                onStart = { isLoading = true },
                                onSuccess = { _, _ ->
                                    isLoading = false
                                    imageLoadError = false
                                },
                                onError = { _, _ ->
                                    isLoading = false
                                    imageLoadError = true
                                }
                            )
                            .build(),
                        contentDescription = localizedName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            else -> {
                // Tier 4: Emoji placeholder (no image available)
                Text(
                    text = getCategoryEmoji(drawing.category),
                    fontSize = 48.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        // Error badge (only for remote images that failed)
        if (showErrorBadge && imageLoadError && !drawing.isLocal) {
            ImageErrorBadge(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            )
        }
    }
}

/**
 * Returns emoji for category (matches SuggestedDrawingsCarousel.kt)
 */
private fun getCategoryEmoji(category: String): String {
    return when (category.lowercase()) {
        "animals" -> "🐾"
        "shapes" -> "🔷"
        "nature" -> "🌿"
        "food" -> "🍎"
        "vehicles" -> "🚗"
        "characters" -> "👤"
        "objects" -> "🎨"
        else -> "✏️"
    }
}
