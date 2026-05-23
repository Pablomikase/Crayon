package com.pdaa.crayon.common.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue

/**
 * Category-specific animations for expandable headers and card transitions.
 */
object CategoryAnimations {
    /**
     * Animated rotation for category expand/collapse icon.
     * Rotates 180 degrees with bouncy spring animation.
     *
     * @param isExpanded Whether the category is expanded
     * @return Animated rotation value in degrees (0f or 180f)
     */
    @Composable
    fun animateIconRotation(isExpanded: Boolean): Float {
        val rotation by animateFloatAsState(
            targetValue = if (isExpanded) 180f else 0f,
            animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow,
            ),
            label = "icon_rotation",
        )
        return rotation
    }

    /**
     * Enter transition for category cards with staggered animation.
     * Combines fade in, vertical expand, and scale in effects.
     *
     * @param index Card index for staggered delay (max 10 cards)
     * @return Combined enter transition
     */
    fun cardEnterTransition(index: Int): EnterTransition {
        val delay = if (index < 10) index * CrayonAnimations.STAGGER_STEP_MS else 0
        return fadeIn(
            animationSpec = tween(durationMillis = 200, delayMillis = delay),
        ) +
            expandVertically(
                animationSpec = tween(durationMillis = 200, delayMillis = delay),
            ) +
            scaleIn(
                initialScale = 0.8f,
                animationSpec = tween(durationMillis = 200, delayMillis = delay),
            )
    }

    /**
     * Exit transition for category cards.
     * Fast fade out and vertical shrink.
     */
    val cardExitTransition: ExitTransition =
        fadeOut(
            animationSpec = tween(durationMillis = 150),
        ) +
            shrinkVertically(
                animationSpec = tween(durationMillis = 150),
            )
}
