package com.pdaa.crayon.common.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Material 3 Expressive Shape System
// More organic and rounded shapes optimized for child-friendly experiences
// Increased radii for more expressive, playful look
val Shapes =
    Shapes(
        // Extra Small - Elementos muy pequeños
        extraSmall = RoundedCornerShape(4.dp),
        // Small - Chips, badges
        small = RoundedCornerShape(8.dp),
        // Medium - Cards, buttons, inputs (12dp → 16dp more expressive)
        medium = RoundedCornerShape(16.dp),
        // Large - Modals, bottom sheets (16dp → 20dp more generous)
        large = RoundedCornerShape(20.dp),
        // Extra Large - Full-screen dialogs, hero elements (28dp → 32dp very rounded)
        extraLarge = RoundedCornerShape(32.dp),
    )

// Shapes adicionales para casos específicos de Crayon
object CrayonShapes {
    // Canvas y elementos de dibujo
    val canvasContainer = RoundedCornerShape(32.dp)
    val toolButton = RoundedCornerShape(12.dp)
    val colorPicker = RoundedCornerShape(24.dp)

    // Gallery y paintings
    val paintingCard = RoundedCornerShape(20.dp) // Más expresivo que 10.dp actual
    val categoryHeader = RoundedCornerShape(16.dp)

    // Feedback overlays
    val successOverlay = RoundedCornerShape(24.dp)
    val errorMessage = RoundedCornerShape(16.dp)

    // Bottom sheets y modals
    val bottomSheet =
        RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 28.dp,
            bottomStart = 0.dp,
            bottomEnd = 0.dp,
        )

    // Expressive Toolbar shapes
    val toolbarPill = RoundedCornerShape(28.dp) // Pill for thickness preview
    val toolGroupContainer = RoundedCornerShape(20.dp) // Container for grouped tools
    // Note: For expressiveCircle, use androidx.compose.foundation.shape.CircleShape directly

    // Expressive Color Button shapes (morphing animation)
    val colorButtonRest = RoundedCornerShape(28.dp) // Pill shape at rest
    val colorButtonPressed = RoundedCornerShape(20.dp) // More circular when pressed

    // Dialog cards (force update, notification rationale)
    val dialogCard = RoundedCornerShape(28.dp)

    // Expressive button (CTA in dialogs)
    val expressiveButton = RoundedCornerShape(20.dp)

    // Category pill (home categories grid)
    val categoryPill = RoundedCornerShape(40.dp)

    // Color category header chip
    val colorCategoryChip = RoundedCornerShape(8.dp)

    // Badge shape (NEW badge on carousel cards)
    val badge = RoundedCornerShape(8.dp)

    // Color swatch selected state
    val colorSwatchSelected = RoundedCornerShape(12.dp)

    // PlayMode blank canvas asymmetric shape
    val playModeBlankCanvas = RoundedCornerShape(
        topStart = 40.dp,
        topEnd = 16.dp,
        bottomEnd = 40.dp,
        bottomStart = 16.dp,
    )

    // Split button segment dimensions (ToolGroupContainer morphing)
    object SplitButton {
        val outerRadius = 24.dp
        val innerRadiusRest = 4.dp
        val innerRadiusPressed = 16.dp
        val segmentSize = 48.dp
        val gap = 2.dp
    }
}
