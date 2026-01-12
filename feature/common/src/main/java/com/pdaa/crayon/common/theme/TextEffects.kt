package com.pdaa.crayon.common.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle

/**
 * Utility object for creating expressive text effects following Material 3 guidelines.
 * Provides gradient brushes and shadow effects for playful, kid-friendly typography.
 */
object TextEffects {
    /**
     * Creates a linear gradient brush for playful, expressive titles.
     * Perfect for hero text and display styles that need visual impact.
     *
     * @param primary Primary color for the gradient
     * @param secondary Secondary color for the gradient
     * @return Brush with linear gradient
     */
    fun playfulGradient(
        primary: Color,
        secondary: Color
    ): Brush = Brush.linearGradient(
        colors = listOf(primary, secondary)
    )

    /**
     * Creates a bold shadow effect for high contrast text.
     * Useful for text overlaying images or colorful backgrounds.
     *
     * @param color Shadow color (default: Black)
     * @return Shadow with bold, prominent appearance
     */
    fun boldShadow(color: Color = Color.Black): Shadow = Shadow(
        color = color.copy(alpha = 0.6f),
        offset = Offset(0f, 4f),
        blurRadius = 12f
    )

    /**
     * Creates a soft glow effect for emphasis.
     * Adds a subtle halo around text for visual interest.
     *
     * @param color Glow color
     * @return Shadow with soft glow appearance
     */
    fun softGlow(color: Color): Shadow = Shadow(
        color = color.copy(alpha = 0.8f),
        offset = Offset(0f, 0f),
        blurRadius = 16f
    )
}

/**
 * Extension function to apply a gradient brush to a TextStyle.
 *
 * Usage:
 * ```
 * MaterialTheme.typography.displayMedium.withGradient(
 *     TextEffects.playfulGradient(primary, secondary)
 * )
 * ```
 */
fun TextStyle.withGradient(brush: Brush): TextStyle = this.copy(brush = brush)

/**
 * Extension function to apply a bold shadow effect to a TextStyle.
 *
 * Usage:
 * ```
 * MaterialTheme.typography.headlineMedium.withBoldShadow()
 * ```
 */
fun TextStyle.withBoldShadow(): TextStyle = this.copy(shadow = TextEffects.boldShadow())

/**
 * Extension function to apply a soft glow effect to a TextStyle.
 *
 * Usage:
 * ```
 * MaterialTheme.typography.titleLarge.withGlow(Color.Blue)
 * ```
 */
fun TextStyle.withGlow(color: Color): TextStyle = this.copy(shadow = TextEffects.softGlow(color))
