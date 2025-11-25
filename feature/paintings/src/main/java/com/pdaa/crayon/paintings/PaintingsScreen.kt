package com.pdaa.crayon.paintings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import kotlin.math.ceil

@Composable
fun PaintingsScreen(
    modifier: Modifier = Modifier,
    viewModel: PaintingsViewModel = koinViewModel(),
    onPaintingClick: (String) -> Unit = {}
) {
    val state by viewModel.paintingList.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            state.error.isNotEmpty() -> {
                PaintingsEmptyState(
                    modifier = Modifier.fillMaxSize()
                )
            }

            state.data.isEmpty() -> {
                PaintingsEmptyState(
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = state.data,
                        key = { category -> category.name }
                    ) { category ->
                        // Category header
                        CategoryHeader(
                            categoryName = category.name,
                            paintingCount = category.paintings.size,
                            isExpanded = category.isExpanded,
                            onToggle = { viewModel.toggleCategory(category.name) }
                        )

                        // Expandable grid of paintings
                        AnimatedVisibility(
                            visible = category.isExpanded,
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            val gridHeight = calculateGridHeight(
                                itemCount = category.paintings.size,
                                columns = 2
                            )

                            LazyVerticalStaggeredGrid(
                                columns = StaggeredGridCells.Fixed(2),
                                modifier = Modifier.height(gridHeight),
                                contentPadding = PaddingValues(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalItemSpacing = 8.dp,
                                userScrollEnabled = false // Parent LazyColumn handles scrolling
                            ) {
                                items(category.paintings.size) { index ->
                                    val painting = category.paintings[index]
                                    PaintingCard(
                                        painting = painting,
                                        onClick = { onPaintingClick(painting.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Calculates the height needed for the staggered grid based on item count and columns
 * Uses 4:5 aspect ratio (0.8f) for items plus text label height
 */
private fun calculateGridHeight(itemCount: Int, columns: Int): Dp {
    val rows = ceil(itemCount.toFloat() / columns).toInt()
    val itemWidth = 160.dp // Approximate card width
    val itemHeight = itemWidth / 0.8f // 4:5 aspect ratio
    val textHeight = 40.dp // Approximate text label height
    val cardHeight = itemHeight + textHeight
    val verticalSpacing = 8.dp
    val topPadding = 8.dp

    return (cardHeight * rows) + (verticalSpacing * (rows - 1)) + topPadding
}
