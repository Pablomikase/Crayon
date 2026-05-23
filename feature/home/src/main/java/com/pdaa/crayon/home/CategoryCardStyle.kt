package com.pdaa.crayon.home

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonColors
import com.pdaa.crayon.common.theme.light_CustomColor1
import com.pdaa.crayon.common.theme.light_CustomColor2

/**
 * Data class representing the visual style for a category card.
 * Defines pill-shaped form with soft gradient for each category.
 */
data class CategoryStyle(val id: String, val shape: Shape, val gradientBrush: Brush, val contentColor: Color)

/**
 * Object providing category-specific styles following Material 3 Expressive design.
 * Each category has a pill-shaped card with soft gradient colors.
 */
object CategoryStyles {
    /**
     * Returns the visual style for a given category ID.
     *
     * All categories use pill-shaped design (very rounded corners - 40dp).
     * Each category has a unique soft gradient for visual distinctiveness while maintaining elegance.
     *
     * Category color schemes:
     * - Animals: Warm amber gradient (playful, energetic)
     * - Shapes: Blue gradient (structured, clear)
     * - Nature: Green gradient (natural, fresh)
     * - Food: Pink/magenta gradient (appetizing, sweet)
     * - Vehicles: Purple gradient (imaginative, movement)
     * - Characters: Light blue gradient (friendly, approachable)
     * - Objects: Soft pink gradient (creative, artistic)
     *
     * @param categoryId The ID of the category (e.g., "animals", "shapes")
     * @return CategoryStyle with pill shape and soft gradient
     */
    @Composable
    fun getCategoryStyle(categoryId: String): CategoryStyle {
        val colorScheme = MaterialTheme.colorScheme
        val pillShape = RoundedCornerShape(40.dp) // Uniform pill shape for all

        return when (categoryId.lowercase()) {
            "animals" ->
                CategoryStyle(
                    id = categoryId,
                    shape = pillShape,
                    gradientBrush =
                    Brush.verticalGradient(
                        colors =
                        listOf(
                            colorScheme.secondaryContainer, // Lighter amber
                            colorScheme.secondaryContainer.copy(alpha = 0.7f), // Softer bottom
                        ),
                    ),
                    contentColor = colorScheme.onSecondaryContainer,
                )
            "shapes" ->
                CategoryStyle(
                    id = categoryId,
                    shape = pillShape,
                    gradientBrush =
                    Brush.verticalGradient(
                        colors =
                        listOf(
                            colorScheme.primaryContainer, // Light blue
                            colorScheme.primaryContainer.copy(alpha = 0.7f),
                        ),
                    ),
                    contentColor = colorScheme.onPrimaryContainer,
                )
            "nature" ->
                CategoryStyle(
                    id = categoryId,
                    shape = pillShape,
                    gradientBrush =
                    Brush.verticalGradient(
                        colors =
                        listOf(
                            light_CustomColor1.copy(alpha = 0.3f), // Soft lime green
                            light_CustomColor1.copy(alpha = 0.15f),
                        ),
                    ),
                    contentColor = CrayonColors.CategoryContrast.natureDark,
                )
            "food" ->
                CategoryStyle(
                    id = categoryId,
                    shape = pillShape,
                    gradientBrush =
                    Brush.verticalGradient(
                        colors =
                        listOf(
                            colorScheme.tertiaryContainer, // Soft pink
                            colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        ),
                    ),
                    contentColor = colorScheme.onTertiaryContainer,
                )
            "vehicles" ->
                CategoryStyle(
                    id = categoryId,
                    shape = pillShape,
                    gradientBrush =
                    Brush.verticalGradient(
                        colors =
                        listOf(
                            light_CustomColor2.copy(alpha = 0.3f),
                            light_CustomColor2.copy(alpha = 0.15f),
                        ),
                    ),
                    contentColor = CrayonColors.CategoryContrast.vehiclesDark,
                )
            "characters" ->
                CategoryStyle(
                    id = categoryId,
                    shape = pillShape,
                    gradientBrush =
                    Brush.verticalGradient(
                        colors =
                        listOf(
                            colorScheme.primaryContainer, // Light blue
                            colorScheme.primary.copy(alpha = 0.2f), // Slightly deeper blue
                        ),
                    ),
                    contentColor = colorScheme.onPrimaryContainer,
                )
            "objects" ->
                CategoryStyle(
                    id = categoryId,
                    shape = pillShape,
                    gradientBrush =
                    Brush.verticalGradient(
                        colors =
                        listOf(
                            colorScheme.tertiaryContainer.copy(alpha = 0.8f), // Very soft pink
                            colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                        ),
                    ),
                    contentColor = colorScheme.onTertiaryContainer,
                )
            else ->
                CategoryStyle(
                    id = categoryId,
                    shape = pillShape,
                    gradientBrush =
                    Brush.verticalGradient(
                        colors =
                        listOf(
                            colorScheme.surfaceVariant,
                            colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        ),
                    ),
                    contentColor = colorScheme.onSurfaceVariant,
                )
        }
    }
}
