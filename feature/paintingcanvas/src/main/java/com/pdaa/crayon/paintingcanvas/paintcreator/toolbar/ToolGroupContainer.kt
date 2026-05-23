package com.pdaa.crayon.paintingcanvas.paintcreator.toolbar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.pdaa.crayon.common.theme.CrayonAnimations

/**
 * Split-button style container for Undo, Redo, and Eraser tools.
 * Each segment has its own surface with asymmetric corners following M3 Expressive:
 * - Outer edges: fully rounded (pill)
 * - Inner edges: small radius where segments meet
 * - 2dp gap between segments
 * - Shape morphing on press (inner corners expand toward pill)
 */
@Composable
fun ToolGroupContainer(
    modifier: Modifier = Modifier,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    undoEnabled: Boolean,
    redoEnabled: Boolean,
    onEraserClick: () -> Unit,
    isEraserActive: Boolean,
) {
    val enterTransition = expandHorizontally(
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
    ) + fadeIn(
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
    )

    val exitTransition = shrinkHorizontally(
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
    ) + fadeOut(
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
    )

    val showUndo = undoEnabled
    val showRedo = redoEnabled

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(SplitButtonSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Undo segment (leading position)
        AnimatedVisibility(
            visible = showUndo,
            enter = enterTransition,
            exit = exitTransition,
        ) {
            SplitSegment(
                onClick = onUndoClick,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                startRadiusRest = OuterRadius,
                endRadiusRest = InnerRadius,
                startRadiusPressed = OuterRadius,
                endRadiusPressed = PressedInnerRadius,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = stringResource(
                        id = com.pdaa.crayon.ui.common.R.string.undo_description_button,
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Redo segment (middle position)
        AnimatedVisibility(
            visible = showRedo,
            enter = enterTransition,
            exit = exitTransition,
        ) {
            val startRadius = if (showUndo) InnerRadius else OuterRadius
            SplitSegment(
                onClick = onRedoClick,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                startRadiusRest = startRadius,
                endRadiusRest = InnerRadius,
                startRadiusPressed = if (showUndo) PressedInnerRadius else OuterRadius,
                endRadiusPressed = PressedInnerRadius,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Redo,
                    contentDescription = stringResource(
                        id = com.pdaa.crayon.ui.common.R.string.redo_description_button,
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Eraser segment (trailing position, always visible)
        EraserSegment(
            onClick = onEraserClick,
            isActive = isEraserActive,
            isOnlySegment = !showUndo && !showRedo,
        )
    }
}

/**
 * A single segment of the split button group with M3 Expressive press interaction.
 * On press: scale shrinks and inner corners morph toward a more rounded shape.
 */
@Composable
private fun SplitSegment(
    onClick: () -> Unit,
    color: Color,
    startRadiusRest: Dp,
    endRadiusRest: Dp,
    startRadiusPressed: Dp,
    endRadiusPressed: Dp,
    content: @Composable () -> Unit,
) {
    val currentOnClick by rememberUpdatedState(onClick)
    var isPressed by remember { mutableStateOf(false) }

    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "segment_press",
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed) CrayonAnimations.TOOLBAR_PRESSED_SCALE else CrayonAnimations.DEFAULT_SCALE,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "segment_scale",
    )

    val startRadius = lerp(startRadiusRest, startRadiusPressed, pressProgress)
    val endRadius = lerp(endRadiusRest, endRadiusPressed, pressProgress)
    val shape = RoundedCornerShape(
        topStart = startRadius,
        bottomStart = startRadius,
        topEnd = endRadius,
        bottomEnd = endRadius,
    )

    Surface(
        modifier = Modifier.scale(scale),
        shape = shape,
        color = color,
        shadowElevation = 3.dp,
    ) {
        Box(
            modifier = Modifier
                .size(SegmentSize)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            val released = tryAwaitRelease()
                            isPressed = false
                            if (released) currentOnClick()
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun EraserSegment(onClick: () -> Unit, isActive: Boolean, isOnlySegment: Boolean) {
    val currentOnClick by rememberUpdatedState(onClick)
    var isPressed by remember { mutableStateOf(false) }

    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "eraser_press",
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> CrayonAnimations.TOOLBAR_PRESSED_SCALE
            isActive -> CrayonAnimations.TOOLBAR_SELECTED_SCALE
            else -> CrayonAnimations.DEFAULT_SCALE
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "eraser_scale",
    )

    val iconColor by animateColorAsState(
        targetValue = if (isActive) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(300),
        label = "eraser_icon_color",
    )

    val containerColor by animateColorAsState(
        targetValue = if (isActive) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(300),
        label = "eraser_container_color",
    )

    // Shape: when only segment → pill, when trailing → asymmetric
    // On press: inner corners morph more rounded
    val startRadiusRest = if (isOnlySegment) OuterRadius else InnerRadius
    val startRadiusPressed = if (isOnlySegment) OuterRadius else PressedInnerRadius

    val startRadius = lerp(startRadiusRest, startRadiusPressed, pressProgress)
    val endRadius = OuterRadius // Trailing always has rounded end

    val shape = RoundedCornerShape(
        topStart = startRadius,
        bottomStart = startRadius,
        topEnd = endRadius,
        bottomEnd = endRadius,
    )

    Surface(
        modifier = Modifier.scale(scale),
        shape = shape,
        color = containerColor,
        shadowElevation = 3.dp,
    ) {
        Box(
            modifier = Modifier
                .size(SegmentSize)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            val released = tryAwaitRelease()
                            isPressed = false
                            if (released) currentOnClick()
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = CrayonIcons.InkEraser,
                contentDescription = stringResource(
                    id = com.pdaa.crayon.ui.common.R.string.eraser_description_button,
                ),
                tint = iconColor,
            )
        }
    }
}

// Split button shape constants
private val SegmentSize = 48.dp
private val SplitButtonSpacing = 2.dp
private val OuterRadius = 24.dp // Fully rounded (pill) for outer edges
private val InnerRadius = 4.dp // Small radius where segments meet (rest)
private val PressedInnerRadius = 16.dp // Morphed inner radius on press (more rounded)
