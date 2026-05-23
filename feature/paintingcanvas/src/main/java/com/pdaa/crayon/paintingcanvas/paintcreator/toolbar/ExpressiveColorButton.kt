package com.pdaa.crayon.paintingcanvas.paintcreator.toolbar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.pdaa.crayon.common.theme.CrayonAnimations
import kotlinx.coroutines.launch

/**
 * An expressive pill-shaped button for opening the color picker.
 * Features:
 * - Shape morphing animation on press (pill → more rounded)
 * - Color splash effect when the selected color changes
 * - Spring scale animation on press
 * - Current brush color as background with automatic contrast icon
 * - Full width utilization for maximum touch area
 */
@Composable
fun ExpressiveColorButton(
    modifier: Modifier = Modifier,
    currentColor: Color,
    onClick: () -> Unit,
    isDisabled: Boolean = false,
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }

    // Disabled state animations
    val disabledAlpha by animateFloatAsState(
        targetValue = if (isDisabled) CrayonAnimations.DISABLED_ALPHA else 1f,
        animationSpec = CrayonAnimations.colorButtonPressSpring,
        label = "disabled_alpha",
    )
    val disabledScale by animateFloatAsState(
        targetValue = if (isDisabled) CrayonAnimations.DISABLED_SCALE else 1f,
        animationSpec = CrayonAnimations.colorButtonPressSpring,
        label = "disabled_scale",
    )

    // Track press state for shape morphing
    var isPressed by remember { mutableStateOf(false) }

    // Shape morphing animation (0f = rest/pill, 1f = pressed/more circular)
    val shapeMorphProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = CrayonAnimations.colorButtonPressSpring,
        label = "shapeMorph",
    )

    // Color splash effect state
    var splashColor by remember { mutableStateOf(currentColor) }
    val splashProgress = remember { Animatable(0f) }

    // Trigger splash effect when color changes
    LaunchedEffect(currentColor) {
        if (splashColor != currentColor) {
            splashColor = currentColor
            splashProgress.snapTo(0f)
            splashProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(CrayonAnimations.COLOR_SPLASH_DURATION_MS),
            )
        }
    }

    // Determine icon color based on background luminance for contrast
    val iconColor = if (currentColor.luminance() > 0.5f) {
        Color.Black.copy(alpha = 0.7f)
    } else {
        Color.White.copy(alpha = 0.9f)
    }

    // Interpolate corner radius for shape morphing (28dp pill → 20dp more rounded on press)
    val cornerRadius = lerp(28.dp, 20.dp, shapeMorphProgress)
    val morphingShape = RoundedCornerShape(cornerRadius)

    // Main surface fills all available space
    Surface(
        modifier = modifier
            .height(56.dp)
            .graphicsLayer {
                alpha = disabledAlpha
                scaleX = disabledScale * scale.value
                scaleY = disabledScale * scale.value
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        scope.launch {
                            scale.animateTo(
                                CrayonAnimations.TOOLBAR_PRESSED_SCALE,
                                CrayonAnimations.colorButtonPressSpring,
                            )
                        }
                        val released = tryAwaitRelease()
                        isPressed = false
                        scope.launch {
                            scale.animateTo(
                                CrayonAnimations.DEFAULT_SCALE,
                                CrayonAnimations.colorButtonPressSpring,
                            )
                        }
                        if (released) currentOnClick()
                    },
                )
            },
        shape = morphingShape,
        color = currentColor,
        shadowElevation = 4.dp,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            // Color splash effect overlay
            if (splashProgress.value > 0f && splashProgress.value < 1f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxRadius = maxOf(size.width, size.height)
                    val currentRadius = maxRadius * splashProgress.value
                    val alpha = (1f - splashProgress.value) * 0.5f

                    drawCircle(
                        color = splashColor.copy(alpha = alpha),
                        radius = currentRadius,
                        center = Offset(size.width / 2, size.height / 2),
                    )
                }
            }

            // Palette icon
            Icon(
                imageVector = Icons.Default.Palette,
                contentDescription = stringResource(
                    id = com.pdaa.crayon.ui.common.R.string.color_picker_description,
                ),
                tint = iconColor,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}
