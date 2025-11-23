package com.pdaa.crayon.paintings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel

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

            state.data.all { it.isEmpty() } -> {
                PaintingsEmptyState(
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    state.data.forEach { paintingsList ->
                        if (paintingsList.isNotEmpty()) {
                            // Section header - spans full width
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = paintingsList.first().drawingName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp, bottom = 4.dp)
                                )
                            }

                            // Painting cards
                            items(paintingsList.size) { index ->
                                PaintingCard(
                                    painting = paintingsList[index],
                                    onClick = { onPaintingClick(paintingsList[index].id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
