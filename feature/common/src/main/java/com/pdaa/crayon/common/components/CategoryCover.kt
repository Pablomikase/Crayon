package com.pdaa.crayon.common.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pdaa.crayon.common.utils.CategoryCovers

private val DefaultCoverSize = 72.dp

/**
 * Cover of a drawing category: the bundled catalog drawing when the category has one,
 * otherwise the remote icon from the manifest. When neither exists the box stays empty,
 * so the category name carries the identity.
 *
 * @param contentDescription Localized category name for assistive technologies, or null
 * when the name is already shown next to the cover.
 */
@Composable
fun CategoryCover(
    categoryId: String,
    iconUrl: String,
    modifier: Modifier = Modifier,
    size: Dp = DefaultCoverSize,
    contentDescription: String? = null,
) {
    val bundledCover = CategoryCovers.bundledCoverFor(categoryId)
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        when {
            bundledCover != null -> Image(
                painter = painterResource(bundledCover),
                contentDescription = contentDescription,
                modifier = Modifier.size(size),
                contentScale = ContentScale.Fit,
            )
            iconUrl.isNotEmpty() -> AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(iconUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                modifier = Modifier.size(size),
                contentScale = ContentScale.Fit,
            )
        }
    }
}
