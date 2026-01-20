package com.pdaa.crayon.paintingcanvas.paintcreator.toolbar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonShapes

/**
 * A grouped container for Undo, Redo, and Eraser tools.
 * Features spring animations on press and color transitions for eraser active state.
 */
@Composable
fun ToolGroupContainer(
    modifier: Modifier = Modifier,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    redoEnabled: Boolean,
    onEraserClick: () -> Unit,
    isEraserActive: Boolean
) {
    Surface(
        modifier = modifier,
        shape = CrayonShapes.toolGroupContainer,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Undo button
            IconButton(
                onClick = onUndoClick,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = stringResource(
                        id = com.pdaa.crayon.ui.common.R.string.undo_description_button
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Redo button
            IconButton(
                onClick = onRedoClick,
                enabled = redoEnabled,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Redo,
                    contentDescription = stringResource(
                        id = com.pdaa.crayon.ui.common.R.string.redo_description_button
                    ),
                    tint = if (redoEnabled) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                    }
                )
            }

            // Vertical divider
            Box(
                modifier = Modifier
                    .height(32.dp)
                    .width(1.dp)
                    .padding(vertical = 4.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier
                        .width(1.dp)
                        .height(24.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }

            // Eraser button with animation
            EraserToolButton(
                onClick = onEraserClick,
                isActive = isEraserActive
            )
        }
    }
}

@Composable
private fun EraserToolButton(
    onClick: () -> Unit,
    isActive: Boolean
) {
    val iconColor by animateColorAsState(
        targetValue = if (isActive) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(300),
        label = "eraser_color"
    )

    val scale by animateFloatAsState(
        targetValue = if (isActive) {
            CrayonAnimations.TOOLBAR_SELECTED_SCALE
        } else {
            CrayonAnimations.DEFAULT_SCALE
        },
        animationSpec = CrayonAnimations.toolbarSelectionSpring,
        label = "eraser_scale"
    )

    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .scale(scale)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = stringResource(
                id = com.pdaa.crayon.ui.common.R.string.eraser_description_button
            ),
            tint = iconColor
        )
    }
}
