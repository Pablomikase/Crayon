package com.pdaa.crayon.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel

/**
 * Home screen displaying recent paintings, new drawings, suggestions, and categories.
 * Main entry point for the app with on-demand sync.
 */
@Composable
fun HomeScreen(
    onNavigateToCanvas: (Int) -> Unit,
    onNavigateToPaintingDetail: (String) -> Unit,
    onNavigateToDrawings: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        when {
            state.isLoading -> {
                HomeLoadingState(modifier = Modifier.align(Alignment.Center))
            }

            state.error != null -> {
                HomeErrorState(
                    modifier = Modifier.align(Alignment.Center),
                    errorMessage = state.error!!
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Welcome header
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = "Welcome!",
                                style = MaterialTheme.typography.headlineLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "What would you like to create today?",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Recent Paintings Carousel
                    if (state.recentPaintings.isNotEmpty()) {
                        item {
                            RecentPaintingsCarousel(
                                paintings = state.recentPaintings,
                                allDrawings = state.allDrawings,
                                onPaintingClick = onNavigateToPaintingDetail
                            )
                        }
                    }

                    // New Drawings Carousel
                    if (state.newDrawings.isNotEmpty()) {
                        item {
                            NewDrawingsCarousel(
                                drawings = state.newDrawings,
                                allDrawings = state.allDrawings,
                                onDrawingClick = { drawing ->
                                    // Track selection
                                    viewModel.onNewDrawingExplored(drawing)

                                    // Find drawing index in complete list
                                    val index = state.allDrawings.indexOfFirst { it.id == drawing.id }
                                    if (index != -1) {
                                        onNavigateToCanvas(index)
                                    }
                                }
                            )
                        }
                    }

                    // Suggested Drawings Carousel
                    if (state.suggestedDrawings.isNotEmpty()) {
                        item {
                            SuggestedDrawingsCarousel(
                                drawings = state.suggestedDrawings,
                                allDrawings = state.allDrawings,
                                onDrawingClick = { drawing ->
                                    // Track selection
                                    viewModel.onSuggestedDrawingSelected(drawing)

                                    // Find drawing index in complete list
                                    val index = state.allDrawings.indexOfFirst { it.id == drawing.id }
                                    if (index != -1) {
                                        onNavigateToCanvas(index)
                                    }
                                }
                            )
                        }
                    }

                    // Categories Grid
                    item {
                        CategoriesGrid(
                            categories = state.categories,
                            onCategoryClick = { category ->
                                // Navigate to drawings tab
                                onNavigateToDrawings()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeLoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "⏳",
            style = MaterialTheme.typography.displayLarge
        )
        Text(
            text = "Cargando...",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HomeErrorState(
    modifier: Modifier = Modifier,
    errorMessage: String
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "😕",
            style = MaterialTheme.typography.displayLarge
        )
        Text(
            text = "Oops!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )
        Text(
            text = "No pudimos cargar la pantalla",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
