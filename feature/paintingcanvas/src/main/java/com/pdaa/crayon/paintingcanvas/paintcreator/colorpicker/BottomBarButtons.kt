package com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LineWeight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonAnimations

@Composable
fun UndoButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    IconButton(
        modifier = modifier,
        onClick = { onClick() },
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Undo,
            contentDescription = stringResource(id = com.pdaa.crayon.ui.common.R.string.undo_description_button),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun SelectThicknessButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    IconButton(
        modifier = modifier,
        onClick = { onClick() },
    ) {
        Icon(
            imageVector = Icons.Default.LineWeight,
            contentDescription = stringResource(
                id = com.pdaa.crayon.ui.common.R.string.select_thickness_description_button,
            ),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun SavePaintButton(
    modifier: Modifier,
    onClick: () -> Unit,
    isSaving: Boolean = false,
    showSuccessAnimation: Boolean = false,
) {
    // Scale animation: 1.0 → 0.9 (saving) → 1.3 (success) → 1.0
    val targetScale = when {
        showSuccessAnimation -> 1.3f
        isSaving -> 0.9f
        else -> 1.0f
    }

    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "save_button_scale",
    )

    // Rotation animation: 360° spin on success
    val rotation by animateFloatAsState(
        targetValue = if (showSuccessAnimation) 360f else 0f,
        animationSpec = tween(
            durationMillis = 600,
            easing = FastOutSlowInEasing,
        ),
        label = "save_button_rotation",
    )

    // Color animation: Gray → Secondary (saving) → Tertiary (success) → Gray
    // Uses Material 3 Expressive theme colors for consistency and dynamic color support
    val iconColor by animateColorAsState(
        targetValue = when {
            showSuccessAnimation -> MaterialTheme.colorScheme.tertiary // Vibrant pink/magenta - expressive success
            isSaving -> MaterialTheme.colorScheme.secondary // Vibrant orange/amber - processing state
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = CrayonAnimations.colorTween,
        label = "save_button_color",
    )

    IconButton(
        modifier = modifier
            .scale(scale)
            .rotate(rotation),
        onClick = { onClick() },
        enabled = !isSaving,
    ) {
        Icon(
            imageVector = if (showSuccessAnimation) {
                Icons.Default.Check
            } else {
                Icons.Default.Save
            },
            contentDescription = null,
            tint = iconColor,
        )
    }
}

@Composable
fun RedoButton(modifier: Modifier = Modifier, onClick: () -> Unit, enabled: Boolean = true) {
    IconButton(
        modifier = modifier,
        onClick = onClick,
        enabled = enabled,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Redo,
            contentDescription = stringResource(com.pdaa.crayon.ui.common.R.string.redo_description_button),
            tint =
            if (enabled) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
            },
        )
    }
}

@Composable
fun EraserButton(modifier: Modifier = Modifier, onClick: () -> Unit, isActive: Boolean = false) {
    val iconColor by animateColorAsState(
        targetValue = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(300),
        label = "eraser_color",
    )

    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.1f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "eraser_scale",
    )

    IconButton(
        modifier = modifier.scale(scale),
        onClick = onClick,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Backspace,
            contentDescription = stringResource(com.pdaa.crayon.ui.common.R.string.eraser_description_button),
            tint = iconColor,
        )
    }
}

/**
 * Top bar save button with the same circular style as the back button.
 * Includes scale, rotation and color animations for save states.
 */
@Composable
fun TopBarSaveButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    isSaving: Boolean = false,
    showSuccessAnimation: Boolean = false,
) {
    // Scale animation: 1.0 → 0.9 (saving) → 1.3 (success) → 1.0
    val targetScale = when {
        showSuccessAnimation -> CrayonAnimations.SUCCESS_SCALE
        isSaving -> CrayonAnimations.PRESSED_SCALE
        else -> CrayonAnimations.DEFAULT_SCALE
    }

    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "top_bar_save_scale",
    )

    // Rotation animation: 360° spin on success
    val rotation by animateFloatAsState(
        targetValue = if (showSuccessAnimation) 360f else 0f,
        animationSpec = tween(
            durationMillis = 600,
            easing = FastOutSlowInEasing,
        ),
        label = "top_bar_save_rotation",
    )

    // Color animation for icon
    val iconColor by animateColorAsState(
        targetValue = when {
            showSuccessAnimation -> MaterialTheme.colorScheme.tertiary
            isSaving -> MaterialTheme.colorScheme.secondary
            else -> MaterialTheme.colorScheme.onSurface
        },
        animationSpec = CrayonAnimations.colorTween,
        label = "top_bar_save_color",
    )

    Surface(
        modifier = modifier
            .padding(horizontal = 8.dp)
            .size(48.dp)
            .scale(scale)
            .rotate(rotation),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        onClick = { if (!isSaving) onClick() },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = if (showSuccessAnimation) {
                    Icons.Default.Check
                } else {
                    Icons.Default.Save
                },
                contentDescription = stringResource(com.pdaa.crayon.ui.common.R.string.save_description_button),
                tint = iconColor,
            )
        }
    }
}
