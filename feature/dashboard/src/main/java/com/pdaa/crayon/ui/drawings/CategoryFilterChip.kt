package com.pdaa.crayon.ui.drawings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.components.CategoryCover
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonSpacing
import com.pdaa.crayon.common.theme.bounceClickable
import kotlinx.coroutines.delay

/**
 * Category filter chip component following Material 3 Button Groups guidelines.
 *
 * Features:
 * - Two visual states: unselected (pill shape, transparent) and selected (rounded rectangle, primary color)
 * - Shape morphing animation between states
 * - Scale animation on selection (1.0 -> 1.1 -> 1.0)
 * - Press feedback with bounceClickable
 *
 * @param categoryId The category identifier, used to resolve its cover
 * @param iconUrl The remote icon of the category from the manifest (may be empty)
 * @param categoryName The localized name of the category
 * @param isSelected Whether the chip is currently selected
 * @param onClick Callback invoked when the chip is clicked
 * @param modifier Optional modifier for the chip
 *
 * Reference: https://m3.material.io/components/button-groups/guidelines
 */
@Composable
fun CategoryFilterChip(
    categoryId: String,
    iconUrl: String,
    categoryName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Animated shape: pill (50dp) when unselected, rounded rectangle (12dp) when selected
    val borderRadius by animateDpAsState(
        targetValue = if (isSelected) 12.dp else 50.dp,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 180f),
        label = "chip_border_radius",
    )

    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 180f),
        label = "chip_background",
    )

    var targetScale by remember { mutableStateOf(1f) }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = CrayonAnimations.playfulSpring,
        label = "chip_selection_scale",
    )

    LaunchedEffect(isSelected) {
        if (isSelected) {
            // Trigger scale animation: 1.0 -> 1.1 -> 1.0
            targetScale = 1.1f
            delay(100)
            targetScale = 1.0f
        } else {
            targetScale = 1.0f
        }
    }

    // Surface with bounceClickable modifier and scale
    Surface(
        modifier = modifier
            .scale(scale)
            .bounceClickable { onClick() }
            .semantics {
                selected = isSelected
            },
        shape = RoundedCornerShape(borderRadius),
        color = backgroundColor,
        border = if (!isSelected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        } else {
            null
        },
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = CrayonSpacing.md, vertical = CrayonSpacing.sm)
                .heightIn(min = CategoryChipCoverSize),
            horizontalArrangement = Arrangement.spacedBy(CrayonSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryCover(
                categoryId = categoryId,
                iconUrl = iconUrl,
                size = CategoryChipCoverSize,
            )

            // Category name
            Text(
                text = categoryName,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }
    }
}

private val CategoryChipCoverSize = 28.dp
