package com.pdaa.crayon.paintings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.components.CrayonLoadingIndicator
import com.pdaa.crayon.common.theme.CategoryAnimations
import com.pdaa.crayon.common.theme.CrayonSpacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun PaintingsScreen(
    modifier: Modifier = Modifier,
    viewModel: PaintingsViewModel = koinViewModel(),
    onPaintingClick: (String) -> Unit = {},
) {
    val state by viewModel.paintingList.collectAsState()
    val systemBarsPadding = WindowInsets.systemBars.asPaddingValues()

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        when {
            state.isLoading -> {
                CrayonLoadingIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    size = 64.dp,
                )
            }

            state.error.isNotEmpty() -> {
                PaintingsEmptyState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = systemBarsPadding.calculateTopPadding() + 56.dp),
                )
            }

            state.data.isEmpty() -> {
                PaintingsEmptyState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = systemBarsPadding.calculateTopPadding() + 56.dp),
                )
            }

            else -> {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Adaptive(minSize = 180.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = CrayonSpacing.md,
                        end = CrayonSpacing.md,
                        top = systemBarsPadding.calculateTopPadding() + 56.dp,
                        bottom = systemBarsPadding.calculateBottomPadding() + 80.dp,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(CrayonSpacing.xs),
                    verticalItemSpacing = CrayonSpacing.xs,
                ) {
                    // Iterate through categories
                    state.data.forEach { category ->
                        // Category header (full width)
                        item(span = StaggeredGridItemSpan.FullLine) {
                            VisualCategoryHeader(
                                drawingName = category.name,
                                paintingCount = category.paintings.size,
                                isExpanded = category.isExpanded,
                                onToggle = { viewModel.toggleCategory(category.name) },
                                drawingSourceId = category.drawingSourceId,
                                drawingThumbnailUrl = category.drawingThumbnailUrl,
                                drawingThumbnailPath = category.drawingThumbnailPath,
                                isLocalDrawing = category.isLocalDrawing,
                                isBlankCanvas = category.isBlankCanvas,
                            )
                        }

                        // Paintings grid (staggered) - with animated visibility
                        items(
                            items = category.paintings,
                            key = { it.id },
                        ) { painting ->
                            val index = category.paintings.indexOf(painting)

                            AnimatedVisibility(
                                visible = category.isExpanded,
                                enter = CategoryAnimations.cardEnterTransition(index),
                                exit = CategoryAnimations.cardExitTransition,
                            ) {
                                PaintingCard(
                                    painting = painting,
                                    onClick = { onPaintingClick(painting.id) },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Title at top - positioned above content
        Text(
            text = stringResource(R.string.paintings_screen_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = systemBarsPadding.calculateTopPadding() + CrayonSpacing.md,
                    start = CrayonSpacing.md,
                    end = CrayonSpacing.md,
                ),
        )
    }
}
