package com.pdaa.crayon.ui.drawings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CategoryAnimations
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonShapes
import com.pdaa.crayon.paintings.VisualCounter
import com.pdaa.crayon.ui.drawings.data.DrawingCategory

/**
 * Visual category header component for expandable drawings catalog
 * Kid-friendly design with emoji, visual counter, and animated expand/collapse icon
 * Follows Material 3 Expressive design principles
 *
 * @param category The category data to display
 * @param isExpanded Current expansion state
 * @param onToggle Callback when header is tapped to toggle expansion
 * @param modifier Optional modifier for additional styling
 */
@Composable
fun DrawingCategoryHeader(
    category: DrawingCategory,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPressed by remember { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current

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
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onToggle() },
                )
            }
            .semantics {
                contentDescription = "${category.categoryName}, ${category.drawings.size} dibujos, " +
                    if (isExpanded) "expandido" else "colapsado"
                role = Role.Button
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
            // Left side: Emoji + Visual counter + Category name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Large emoji for visual identification
                Text(
                    text = category.emoji,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(end = 4.dp),
                )

                // Visual counter with colored dots
                VisualCounter(
                    count = category.drawings.size,
                    animate = false,
                )

                // Category name
                Column {
                    Text(
                        text = category.categoryName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Right side: Animated expand/collapse icon
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) {
                    "Colapsar ${category.categoryName}"
                } else {
                    "Expandir ${category.categoryName}"
                },
                modifier = Modifier
                    .size(24.dp)
                    .rotate(rotation),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
