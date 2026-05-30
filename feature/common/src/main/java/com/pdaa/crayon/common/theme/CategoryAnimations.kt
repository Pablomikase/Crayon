package com.pdaa.crayon.common.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue

object CategoryAnimations {
    @Composable
    fun animateIconRotation(isExpanded: Boolean): Float {
        val rotation by animateFloatAsState(
            targetValue = if (isExpanded) 180f else 0f,
            animationSpec = CrayonAnimations.springyBounce,
            label = "icon_rotation",
        )
        return rotation
    }

    fun cardEnterTransition(index: Int): EnterTransition {
        val delay = if (index < 10) index * CrayonAnimations.STAGGER_STEP_MS else 0
        return fadeIn(
            animationSpec = tween(
                durationMillis = CrayonAnimations.TWEEN_QUICK_MS,
                delayMillis = delay,
            ),
        ) +
            expandVertically(
                animationSpec = tween(
                    durationMillis = CrayonAnimations.TWEEN_QUICK_MS,
                    delayMillis = delay,
                ),
            ) +
            scaleIn(
                initialScale = 0.8f,
                animationSpec = tween(
                    durationMillis = CrayonAnimations.TWEEN_QUICK_MS,
                    delayMillis = delay,
                ),
            )
    }

    val cardExitTransition: ExitTransition =
        fadeOut(
            animationSpec = tween(durationMillis = CrayonAnimations.TWEEN_QUICK_MS / 2),
        ) +
            shrinkVertically(
                animationSpec = tween(durationMillis = CrayonAnimations.TWEEN_QUICK_MS / 2),
            )
}
