package com.pdaa.crayon.common.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Material 3 Expressive Shape System
// More organic and rounded shapes optimized for child-friendly experiences
val Shapes = Shapes(
    // Extra Small - Elementos muy pequeños
    extraSmall = RoundedCornerShape(4.dp),

    // Small - Chips, badges
    small = RoundedCornerShape(8.dp),

    // Medium - Cards, buttons, inputs
    medium = RoundedCornerShape(12.dp),

    // Large - Modals, bottom sheets
    large = RoundedCornerShape(16.dp),

    // Extra Large - Full-screen dialogs, hero elements
    extraLarge = RoundedCornerShape(28.dp)
)

// Shapes adicionales para casos específicos de Crayon
object CrayonShapes {
    // Canvas y elementos de dibujo
    val canvasContainer = RoundedCornerShape(16.dp)
    val toolButton = RoundedCornerShape(12.dp)
    val colorPicker = RoundedCornerShape(24.dp)

    // Gallery y paintings
    val paintingCard = RoundedCornerShape(20.dp)  // Más expresivo que 10.dp actual
    val categoryHeader = RoundedCornerShape(16.dp)

    // Feedback overlays
    val successOverlay = RoundedCornerShape(24.dp)
    val errorMessage = RoundedCornerShape(16.dp)

    // Bottom sheets y modals
    val bottomSheet = RoundedCornerShape(
        topStart = 28.dp,
        topEnd = 28.dp,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    )
}
