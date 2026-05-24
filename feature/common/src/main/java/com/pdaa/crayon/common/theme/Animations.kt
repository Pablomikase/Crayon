package com.pdaa.crayon.common.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch

object CrayonAnimations {

    // ── Spring vocabulary (sorted slowest → fastest) ──
    // Tuned for ages 3-7: moderate reduction from M3 defaults so children
    // can track the movement visually while interactions stay responsive.

    val gentleSpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.5f,
        stiffness = 120f,
    )

    val playfulSpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.5f,
        stiffness = 180f,
    )

    val snappySpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.55f,
        stiffness = 300f,
    )

    val springyBounce: AnimationSpec<Float> = spring(
        dampingRatio = 0.4f,
        stiffness = 120f,
    )

    // ── Backward-compatible aliases ──

    val scaleSpring: AnimationSpec<Float> = playfulSpring
    val rotationSpring: AnimationSpec<Float> = springyBounce
    val toolbarPressSpring: AnimationSpec<Float> = snappySpring
    val toolbarSelectionSpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.5f,
        stiffness = 300f,
    )
    val colorButtonPressSpring: AnimationSpec<Float> = playfulSpring

    // ── Tween durations ──

    const val TWEEN_QUICK_MS = 200
    const val TWEEN_STANDARD_MS = 350
    const val TWEEN_SLOW_MS = 600
    const val TWEEN_DRAMATIC_MS = 1000
    const val TWEEN_BREATHING_MS = 2000
    const val TWEEN_BADGE_PULSE_MS = 1800

    val colorTween: AnimationSpec<Color> = tween(durationMillis = TWEEN_STANDARD_MS)

    // ── Scale constants ──

    const val PRESSED_SCALE = 0.9f
    const val SUCCESS_SCALE = 1.3f
    const val DEFAULT_SCALE = 1.0f
    const val TOOLBAR_PRESSED_SCALE = 0.85f
    const val TOOLBAR_SELECTED_SCALE = 1.15f
    const val DISABLED_SCALE = 0.9f
    const val DISABLED_ALPHA = 0.4f

    // ── Timing constants ──

    const val WAVY_LINE_DURATION_MS = 2400
    const val COLOR_SPLASH_DURATION_MS = 500
    const val AUTO_DISMISS_SHORT_MS = 1_500L
    const val AUTO_DISMISS_LONG_MS = 3_000L
    const val STAGGER_STEP_MS = 65

    // ── Tab switch transitions ──

    const val TAB_SWITCH_FADE_IN_MS = 280
    const val TAB_SWITCH_FADE_IN_DELAY_MS = 100
    const val TAB_SWITCH_FADE_OUT_MS = 120

    // ── Composed transitions ──

    fun sectionEnter(): EnterTransition = slideInVertically(
        initialOffsetY = { -it / 2 },
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 120f,
        ),
    ) + fadeIn(animationSpec = tween(TWEEN_STANDARD_MS))

    fun sectionExit(): ExitTransition = fadeOut(animationSpec = tween(TWEEN_QUICK_MS))

    fun toolGroupEnter(): EnterTransition = expandHorizontally(
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 300f),
    ) + fadeIn(
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 300f),
    )

    fun toolGroupExit(): ExitTransition = shrinkHorizontally(
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 300f),
    ) + fadeOut(
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 300f),
    )

    fun categoryExpandEnter(): EnterTransition = fadeIn(animationSpec = tween(TWEEN_STANDARD_MS)) +
        expandVertically(animationSpec = tween(TWEEN_STANDARD_MS))

    fun categoryExpandExit(): ExitTransition = fadeOut(animationSpec = tween(TWEEN_QUICK_MS)) +
        shrinkVertically(animationSpec = tween(TWEEN_QUICK_MS))
}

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
