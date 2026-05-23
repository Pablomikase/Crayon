package com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyHorizontalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.utils.ColorPaletteCategory

@Composable
fun ColorPicker(
    modifier: Modifier = Modifier,
    colorPalettes: List<ColorPaletteCategory>,
    currentColor: Color,
    onColorSelected: (Color) -> Unit,
    onToggleCategory: (Int) -> Unit,
    bottomSpacing: Int = 0,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(0.6f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
    ) {
        items(
            items = colorPalettes,
            key = { it.category },
        ) { palette ->
            ColorCategoryItem(
                modifier = Modifier,
                category = palette,
                currentColor = currentColor,
                onColorSelected = onColorSelected,
                onToggleCategory = { onToggleCategory(colorPalettes.indexOf(palette)) },
            )
        }

        // Spacer at the end for system bar spacing
        if (bottomSpacing > 0) {
            item {
                Spacer(
                    modifier = Modifier.height(bottomSpacing.dp),
                )
            }
        }
    }
}

@Composable
private fun ColorCategoryItem(
    modifier: Modifier = Modifier,
    category: ColorPaletteCategory,
    currentColor: Color,
    onColorSelected: (Color) -> Unit,
    onToggleCategory: () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Category header
        ColorCategoryHeader(
            modifier = Modifier.padding(horizontal = 8.dp),
            category = category.category,
            colorCount = category.colors.size,
            isExpanded = category.isExpanded,
            onToggle = onToggleCategory,
        )

        // Color grid with enter/exit animations
        AnimatedVisibility(
            visible = category.isExpanded,
            enter = fadeIn(
                animationSpec = tween(durationMillis = 300),
            ) + expandVertically(
                animationSpec = tween(durationMillis = 300),
            ),
            exit = fadeOut(
                animationSpec = tween(durationMillis = 200),
            ) + shrinkVertically(
                animationSpec = tween(durationMillis = 200),
            ),
        ) {
            LazyHorizontalStaggeredGrid(
                rows = StaggeredGridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                horizontalItemSpacing = 6.dp,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                items(category.colors) { color ->
                    SingleColor(
                        modifier = Modifier,
                        color = color,
                        isSelected = color == currentColor,
                        onColorSelected = onColorSelected,
                    )
                }
            }
        }
    }
}

/**
 * Single color component with Material Expressive dynamic shapes
 * - Not selected: CircleShape (neutral state)
 * - Selected: RoundedCornerShape (prominent state)
 */
@Composable
fun SingleColor(modifier: Modifier, color: Color, isSelected: Boolean, onColorSelected: (Color) -> Unit) {
    // Material Expressive: Dynamic shape based on selection state
    val colorShape = if (isSelected) {
        RoundedCornerShape(12.dp) // Selected: Rounded square - more prominent
    } else {
        CircleShape // Not selected: Circle - neutral and clean
    }

    Box(
        modifier = modifier
            .size(80.dp)
            .clip(colorShape)
            .background(color = color)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                },
                shape = colorShape,
            )
            .clickable(onClick = { onColorSelected(color) }),
        contentAlignment = Alignment.Center,
    ) {
        // Show checkmark on selected color
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = stringResource(com.pdaa.crayon.ui.common.R.string.color_selected),
                tint = if (color.luminance() > 0.5f) Color.Black else Color.White,
                modifier = Modifier.size(32.dp),
            )
        }
    }
}

/**
 * Extension function to calculate luminance for contrast
 * Returns value between 0 (black) and 1 (white)
 */
private fun Color.luminance(): Float = (0.299f * red + 0.587f * green + 0.114f * blue)
