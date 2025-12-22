package com.pdaa.crayon.common.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.core.Animatable
import kotlinx.coroutines.launch

/**
 * Material 3 Expressive Animation Specs
 * Optimized for playful, delightful interactions for kids
 */
object CrayonAnimations {
    /** Spring spec for scale animations (buttons, cards) */
    val scaleSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    /** Spring spec for rotation animations */
    val rotationSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium
    )

    /** Tween spec for color transitions */
    val colorTween = tween<androidx.compose.ui.graphics.Color>(durationMillis = 300)

    /** Scale values for press interactions */
    const val PRESSED_SCALE = 0.9f
    const val SUCCESS_SCALE = 1.3f
    const val DEFAULT_SCALE = 1.0f
}

/**
 * Modifier extension for spring scale animation on press
 * Usage: Modifier.bounceClickable { onClick() }
 */
fun Modifier.bounceClickable(
    enabled: Boolean = true,
    pressScale: Float = CrayonAnimations.PRESSED_SCALE,
    onClick: () -> Unit
): Modifier = composed {
    val scale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    this
        .scale(scale.value)
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput

            detectTapGestures(
                onPress = {
                    scope.launch {
                        scale.animateTo(pressScale, CrayonAnimations.scaleSpring)
                    }
                    val released = tryAwaitRelease()
                    scope.launch {
                        scale.animateTo(1f, CrayonAnimations.scaleSpring)
                    }
                    if (released) onClick()
                }
            )
        }
}
