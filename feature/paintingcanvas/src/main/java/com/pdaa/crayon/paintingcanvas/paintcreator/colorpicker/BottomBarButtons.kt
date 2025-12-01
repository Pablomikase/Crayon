package com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.pdaa.crayon.paintingcanvas.R

@Composable
fun UndoButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    IconButton(
        modifier = modifier,
        onClick = { onClick() }
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Undo,
            contentDescription = stringResource(id = R.string.undo_description_button),
            tint = Color.Gray
        )
    }
}

@Composable
fun SelectThicknessButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    IconButton(
        modifier = modifier,
        onClick = { onClick() }) {
        Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = stringResource(id = R.string.select_thickness_description_button),
            tint = Color.Gray
        )
    }
}

@Composable
fun SavePaintButton(
    modifier: Modifier,
    onClick: () -> Unit,
    isSaving: Boolean = false,
    showSuccessAnimation: Boolean = false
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
            stiffness = Spring.StiffnessMedium
        ),
        label = "save_button_scale"
    )

    // Rotation animation: 360° spin on success
    val rotation by animateFloatAsState(
        targetValue = if (showSuccessAnimation) 360f else 0f,
        animationSpec = tween(
            durationMillis = 600,
            easing = FastOutSlowInEasing
        ),
        label = "save_button_rotation"
    )

    // Color animation: Gray → Orange (saving) → Green (success) → Gray
    val iconColor by animateColorAsState(
        targetValue = when {
            showSuccessAnimation -> Color(0xFF4CAF50) // Green
            isSaving -> Color(0xFFFF9800) // Orange
            else -> Color.Gray
        },
        animationSpec = tween(durationMillis = 300),
        label = "save_button_color"
    )

    IconButton(
        modifier = modifier
            .scale(scale)
            .rotate(rotation),
        onClick = { onClick() },
        enabled = !isSaving
    ) {
        Icon(
            imageVector = if (showSuccessAnimation)
                Icons.Default.Check
            else
                Icons.Default.Save,
            contentDescription = null,
            tint = iconColor
        )
    }
}