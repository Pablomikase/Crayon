package com.pdaa.crayon.ui.drawings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CategoryAnimations
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.ui.drawings.data.DrawingCategory

/**
 * Expandable catalog of drawings organized by categories
 * Uses LazyVerticalGrid with full-width category headers and grid items
 * Follows Material 3 Expressive design with animated expand/collapse
 *
 * @param categories List of drawing categories with their drawings
 * @param onDrawingClicked Callback when a drawing is selected
 * @param onCategoryToggle Callback when a category header is tapped
 * @param selectedDrawingId ID of the currently selected drawing
 * @param modifier Optional modifier for additional styling
 */
@Composable
fun ExpandableDrawingsCatalog(
    categories: List<DrawingCategory>,
    onDrawingClicked: (DrawingUI) -> Unit,
    onCategoryToggle: (String) -> Unit,
    selectedDrawingId: String,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        modifier = modifier,
        contentPadding = PaddingValues(
            top = WindowInsets.systemBars.asPaddingValues().calculateTopPadding() + 8.dp,
            bottom = 80.dp, // FAB clearance
            start = 8.dp,
            end = 8.dp,
        ),
    ) {
        categories.forEach { category ->
            // Full-width category header
            item(span = { GridItemSpan(maxLineSpan) }) {
                DrawingCategoryHeader(
                    category = category,
                    isExpanded = category.isExpanded,
                    onToggle = { onCategoryToggle(category.categoryKey) },
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }

            // Animated grid items for drawings in this category
            items(
                count = category.drawings.size,
                key = { index -> category.drawings[index].id },
            ) { index ->
                AnimatedVisibility(
                    visible = category.isExpanded,
                    enter = CategoryAnimations.cardEnterTransition(index),
                    exit = CategoryAnimations.cardExitTransition,
                ) {
                    val drawing = category.drawings[index]

                    DrawingCell(
                        modifier = Modifier.padding(12.dp),
                        drawingUI = drawing,
                        onDrawingClicked = onDrawingClicked,
                        isSelected = drawing.id == selectedDrawingId,
                    )
                }
            }

            // Spacer between categories
            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
