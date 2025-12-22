package com.pdaa.crayon.paintings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.utils.DrawingIconMapper

/**
 * Enum defining available thumbnail sizes
 */
enum class ThumbnailSize(val dp: Dp) {
    SMALL(32.dp),
    MEDIUM(48.dp),
    LARGE(64.dp)
}

/**
 * Reusable thumbnail component that displays a drawing's animal icon
 * Designed for kid-friendly visual navigation without requiring text
 *
 * @param drawingName Internal name of the drawing (e.g., "Ardilla", "Leon")
 * @param size Size variant to display (SMALL, MEDIUM, or LARGE)
 * @param circular Whether to use circular or rectangular shape
 * @param showBorder Whether to show outline border
 * @param modifier Optional modifier for additional styling
 */
@Composable
fun DrawingThumbnail(
    drawingName: String,
    size: ThumbnailSize = ThumbnailSize.MEDIUM,
    circular: Boolean = true,
    showBorder: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val iconName = DrawingIconMapper.getDrawingIconName(drawingName)
    val iconRes = context.resources.getIdentifier(
        iconName,
        "drawable",
        context.packageName
    )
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
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null, // Decorative - category name is redundant for screen readers
            modifier = Modifier.size(size.dp * 0.7f),
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}
