package com.pdaa.crayon.paintings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.pdaa.crayon.common.utils.DrawingIconMapper
import java.io.File

/**
 * Enum defining available thumbnail sizes
 */
enum class ThumbnailSize(val dp: Dp) {
    SMALL(32.dp),
    MEDIUM(48.dp),
    LARGE(64.dp)
}

/**
 * Reusable thumbnail component that displays a drawing's thumbnail
 * Supports both local drawable resources and remote URLs
 * Designed for kid-friendly visual navigation without requiring text
 *
 * @param drawingName Internal name of the drawing (e.g., "Ardilla", "Leon", "Caballo")
 * @param size Size variant to display (SMALL, MEDIUM, or LARGE)
 * @param circular Whether to use circular or rectangular shape
 * @param showBorder Whether to show outline border
 * @param drawingSourceId Drawable resource ID for local drawings (null for remote)
 * @param drawingThumbnailUrl Remote URL for drawing thumbnail (null for local)
 * @param drawingThumbnailPath Local file path for downloaded thumbnail (null if not downloaded)
 * @param isLocalDrawing Whether this is a local or remote drawing
 * @param modifier Optional modifier for additional styling
 */
@Composable
fun DrawingThumbnail(
    drawingName: String,
    size: ThumbnailSize = ThumbnailSize.MEDIUM,
    circular: Boolean = true,
    showBorder: Boolean = true,
    drawingSourceId: Int? = null,
    drawingThumbnailUrl: String? = null,
    drawingThumbnailPath: String? = null,
    isLocalDrawing: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = if (circular) CircleShape else MaterialTheme.shapes.small

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(
                if (showBorder) {
                    Modifier.border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        shape = shape
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            // Local drawing with drawable resource
            isLocalDrawing && drawingSourceId != null -> {
                Icon(
                    painter = painterResource(id = drawingSourceId),
                    contentDescription = null,
                    modifier = Modifier.size(size.dp * 0.9f),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            // Remote drawing with downloaded thumbnail path
            !isLocalDrawing && drawingThumbnailPath != null -> {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(File(drawingThumbnailPath))
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier.size(size.dp),
                    contentScale = ContentScale.Crop,
                    loading = {
                        CircularProgressIndicator(
                            modifier = Modifier.size(size.dp * 0.4f),
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    error = {
                        // Fallback to URL if local file failed
                        if (drawingThumbnailUrl != null) {
                            RemoteThumbnail(drawingThumbnailUrl, size)
                        } else {
                            FallbackIcon(drawingName, size)
                        }
                    }
                )
            }

            // Remote drawing with URL (not yet downloaded)
            !isLocalDrawing && drawingThumbnailUrl != null -> {
                RemoteThumbnail(drawingThumbnailUrl, size)
            }

            // Fallback to icon mapper for legacy support
            else -> {
                FallbackIcon(drawingName, size)
            }
        }
    }
}

/**
 * Loads thumbnail from remote URL
 */
@Composable
private fun RemoteThumbnail(
    url: String,
    size: ThumbnailSize
) {
    val context = LocalContext.current

    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context)
            .data(url)
            .crossfade(true)
            .build(),
        contentDescription = null,
        modifier = Modifier.size(size.dp),
        contentScale = ContentScale.Crop,
        loading = {
            CircularProgressIndicator(
                modifier = Modifier.size(size.dp * 0.4f),
                color = MaterialTheme.colorScheme.primary
            )
        },
        error = {
            // Show a placeholder icon on error
            Icon(
                painter = painterResource(id = android.R.drawable.ic_menu_gallery),
                contentDescription = null,
                modifier = Modifier.size(size.dp * 0.6f),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
    )
}

/**
 * Fallback icon using DrawingIconMapper
 */
@Composable
private fun FallbackIcon(
    drawingName: String,
    size: ThumbnailSize
) {
    val context = LocalContext.current
    val iconName = DrawingIconMapper.getDrawingIconName(drawingName)
    val iconRes = context.resources.getIdentifier(
        iconName,
        "drawable",
        context.packageName
    )

    if (iconRes != 0) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(size.dp * 0.7f),
            tint = MaterialTheme.colorScheme.onSurface
        )
    } else {
        // Ultimate fallback
        Icon(
            painter = painterResource(id = android.R.drawable.ic_menu_gallery),
            contentDescription = null,
            modifier = Modifier.size(size.dp * 0.6f),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        )
    }
}
