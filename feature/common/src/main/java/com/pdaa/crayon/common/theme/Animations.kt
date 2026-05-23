package com.pdaa.crayon.common.theme

import androidx.compose.animation.core.Animatable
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
import kotlinx.coroutines.launch

/**
 * Material 3 Expressive Animation Specs
 * Optimized for playful, delightful interactions for kids
 */
object CrayonAnimations {
    /** Spring spec for scale animations (buttons, cards) */
    val scaleSpring: AnimationSpec<Float> =
        spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        )

    /** Spring spec for rotation animations */
    val rotationSpring: AnimationSpec<Float> =
        spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium,
        )

    /** Tween spec for color transitions */
    val colorTween = tween<androidx.compose.ui.graphics.Color>(durationMillis = 300)

    /** Scale values for press interactions */
    const val PRESSED_SCALE = 0.9f
    const val SUCCESS_SCALE = 1.3f
    const val DEFAULT_SCALE = 1.0f

    /** Toolbar-specific scale values */
    const val TOOLBAR_PRESSED_SCALE = 0.85f
    const val TOOLBAR_SELECTED_SCALE = 1.15f

    /** Spring specs for toolbar interactions */
    val toolbarPressSpring: AnimationSpec<Float> =
        spring(
            dampingRatio = 0.5f,
            stiffness = 200f,
        )

    val toolbarSelectionSpring: AnimationSpec<Float> =
        spring(
            dampingRatio = 0.5f,
            stiffness = 400f,
        )

    /** Wavy line animation duration in milliseconds */
    const val WAVY_LINE_DURATION_MS = 2000

    /** Color splash effect duration in milliseconds */
    const val COLOR_SPLASH_DURATION_MS = 400

    /** Spring spec for color button press animation with morphing */
    val colorButtonPressSpring: AnimationSpec<Float> =
        spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        )

    /** Disabled state visual values */
    const val DISABLED_SCALE = 0.9f
    const val DISABLED_ALPHA = 0.4f

    /** Auto-dismiss timing for transient UI feedback (overlays, toasts). */
    const val AUTO_DISMISS_SHORT_MS = 1_500L
    const val AUTO_DISMISS_LONG_MS = 3_000L

    /** Per-item delay used to stagger sequential enter transitions. */
    const val STAGGER_STEP_MS = 50
}

/**
 * Modifier extension for spring scale animation on press
 * Usage: Modifier.bounceClickable { onClick() }
 */
fun Modifier.bounceClickable(
    enabled: Boolean = true,
    pressScale: Float = CrayonAnimations.PRESSED_SCALE,
    onClick: () -> Unit,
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
                },
            )
        }
}
