package com.pdaa.crayon.paintings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CategoryAnimations
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonShapes
import com.pdaa.crayon.ui.common.R as CommonR

/**
 * Visual category header component for kid-friendly navigation
 * Replaces text-based CategoryHeader with visual elements:
 * - Drawing thumbnail (from local drawable or remote URL)
 * - Visual counter (colored dots)
 * - Animated expand/collapse icon
 *
 * Designed to be understood without reading ability
 *
 * @param drawingName Internal name of the drawing (e.g., "Ardilla", "Leon", "Caballo")
 * @param paintingCount Number of paintings in the category
 * @param isExpanded Current expansion state of the category
 * @param onToggle Callback when header is tapped to toggle expansion
 * @param drawingSourceId Drawable resource ID for local drawings (null for remote)
 * @param drawingThumbnailUrl Remote URL for drawing thumbnail (null for local)
 * @param drawingThumbnailPath Local file path for downloaded thumbnail (null if not downloaded)
 * @param isLocalDrawing Whether this is a local or remote drawing
 * @param isBlankCanvas When true, renders a special icon + label instead of the thumbnail
 * @param modifier Optional modifier for additional styling
 */
@Composable
fun VisualCategoryHeader(
    modifier: Modifier = Modifier,
    drawingName: String,
    paintingCount: Int,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    drawingSourceId: Int? = null,
    drawingThumbnailUrl: String? = null,
    drawingThumbnailPath: String? = null,
    isLocalDrawing: Boolean = true,
    isBlankCanvas: Boolean = false,
) {
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) CrayonAnimations.PRESSED_SCALE else CrayonAnimations.DEFAULT_SCALE,
        animationSpec = CrayonAnimations.scaleSpring,
        label = "header_scale",
    )

    val rotation = CategoryAnimations.animateIconRotation(isExpanded)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onToggle() },
                )
            },
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = CrayonShapes.categoryHeader,
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left side: Thumbnail (or blank canvas badge) + Visual counter
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (isBlankCanvas) {
                    BlankCanvasBadge()
                    Text(
                        text = stringResource(CommonR.string.category_blank),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    DrawingThumbnail(
                        drawingName = drawingName,
                        size = ThumbnailSize.MEDIUM,
                        circular = true,
                        showBorder = true,
                        drawingSourceId = drawingSourceId,
                        drawingThumbnailUrl = drawingThumbnailUrl,
                        drawingThumbnailPath = drawingThumbnailPath,
                        isLocalDrawing = isLocalDrawing,
                    )
                }

                VisualCounter(
                    count = paintingCount,
                    animate = false,
                )
            }

            // Right side: Animated expand/collapse icon
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                modifier = Modifier
                    .size(24.dp)
                    .rotate(rotation),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BlankCanvasBadge() {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.tertiaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Brush,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }
}
