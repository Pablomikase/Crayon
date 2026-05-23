package com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdaa.crayon.common.utils.ColorCategory

/**
 * Header for a color category with expand/collapse functionality
 * Kid-friendly design with emoji icons and gradient text
 * Features smooth rotation animation for expand/collapse icon
 */
@Composable
fun ColorCategoryHeader(
    category: ColorCategory,
    colorCount: Int,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Animate icon rotation smoothly
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "expand_icon_rotation",
    )

    // Get localized strings for expand/collapse
    val collapseDescription = stringResource(com.pdaa.crayon.ui.common.R.string.collapse_category)
    val expandDescription = stringResource(com.pdaa.crayon.ui.common.R.string.expand_category)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp), // Increased padding for easier touch
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left side: Emoji + Text with gradient + Color count
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Nature emoji for visual identification
                Text(
                    text = category.iconEmoji,
                    fontSize = 24.sp,
                )

                // Category name with horizontal gradient
                Text(
                    text = stringResource(id = category.displayNameResId),
                    style = MaterialTheme.typography.titleMedium.copy(
                        brush = Brush.horizontalGradient(
                            colors = category.gradientColors,
                        ),
                    ),
                    fontWeight = FontWeight.Bold,
                )

                // Color count
                Text(
                    text = "($colorCount)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Animated expand/collapse icon
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) collapseDescription else expandDescription,
                modifier = Modifier.rotate(rotationAngle),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
