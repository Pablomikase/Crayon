package com.pdaa.crayon.paintings

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment

/**
 * Centralized animation utilities for category expand/collapse interactions
 * Follows Material 3 Expressive design principles with spring physics
 */
object CategoryAnimations {
    /**
     * Animates the expand/collapse icon rotation
     * Rotates 180 degrees with a bouncy spring animation
     *
     * @param isExpanded Current expansion state
     * @return Current rotation value in degrees
     */
    @Composable
    fun animateIconRotation(isExpanded: Boolean): Float {
        val transition = updateTransition(targetState = isExpanded, label = "icon_rotation")
        val rotation by transition.animateFloat(
            transitionSpec = {
                spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            },
            label = "rotation"
        ) { expanded ->
            if (expanded) 180f else 0f
        }
        return rotation
    }

    /**
     * Creates staggered entrance animation for painting cards
     * Uses slide down + fade in + scale for a playful reveal effect
     *
     * Performance optimization: Only first 10 cards animate with stagger,
     * remaining cards appear instantly to avoid lag with large galleries
     *
     * @param index Position of the card in the list
     * @param maxStagger Maximum number of cards to apply stagger animation (default 10)
     * @return EnterTransition for the card
     */
    fun cardEnterTransition(index: Int, maxStagger: Int = 10): EnterTransition {
        val staggerDelay = if (index < maxStagger) {
            200 + (index * 50) // Initial delay 200ms + 50ms per card
        } else {
            0 // No stagger for cards beyond maxStagger
        }

        return fadeIn(
            animationSpec = tween(durationMillis = 600, delayMillis = staggerDelay)
        ) + expandVertically(
            animationSpec = tween(durationMillis = 600, delayMillis = staggerDelay),
            expandFrom = Alignment.Top
        ) + scaleIn(
            initialScale = 0.8f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    /**
     * Exit animation for painting cards when category collapses
     * Fast fade out + shrink for quick dismissal
     */
    val cardExitTransition: ExitTransition = fadeOut(
        animationSpec = tween(durationMillis = 200)
    ) + shrinkVertically(
        animationSpec = tween(durationMillis = 200)
    )
}
