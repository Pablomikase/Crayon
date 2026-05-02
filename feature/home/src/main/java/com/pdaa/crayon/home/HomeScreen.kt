package com.pdaa.crayon.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.pdaa.crayon.common.components.CrayonLoadingIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.home.modes.PlayMode
import com.pdaa.crayon.home.modes.PlayModeHero
import com.pdaa.crayon.ui.common.R
import kotlinx.coroutines.delay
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
    onNavigateToBlankCanvas: () -> Unit = {},
    onNavigateToAdventure: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    // One-shot guard: the staggered entry animation runs once per Composable
    // session. rememberSaveable preserves the flag across configuration
    // changes so a rotation does not replay the animation.
    var hasAnimated by rememberSaveable { mutableStateOf(false) }

    // Visibility flags for the staggered appearance. Initialised from
    // hasAnimated so that after a configuration change the sections remain
    // visible instead of disappearing while the LaunchedEffect short-circuits.
    var showHeader by rememberSaveable { mutableStateOf(hasAnimated) }
    var showRecentPaintings by rememberSaveable { mutableStateOf(hasAnimated) }
    var showNewDrawings by rememberSaveable { mutableStateOf(hasAnimated) }
    var showSuggestedDrawings by rememberSaveable { mutableStateOf(hasAnimated) }
    var showCategories by rememberSaveable { mutableStateOf(hasAnimated) }

    LaunchedEffect(state.isLoading, state.error) {
        if (state.isLoading || state.error != null || hasAnimated) return@LaunchedEffect

        val delayBetweenSections = 100L

        delay(50)
        showHeader = true

        delay(delayBetweenSections)
        showRecentPaintings = true

        delay(delayBetweenSections)
        showNewDrawings = true

        delay(delayBetweenSections)
        showSuggestedDrawings = true

        delay(delayBetweenSections)
        showCategories = true

        hasAnimated = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                        MaterialTheme.colorScheme.surface
                    ),
                    startY = 0f,
                    endY = 1500f
                )
            )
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
                val topInset = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 0.dp,
                        top = topInset + 16.dp,
                        end = 0.dp,
                        bottom = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(32.dp)  // Increased for more "air"
                ) {
                    // Play Mode Hero — primary discovery surface for non-readers
                    item {
                        AnimatedVisibility(
                            visible = showHeader,
                            enter = slideInVertically(
                                initialOffsetY = { -it / 2 },
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ) + fadeIn(animationSpec = tween(300))
                        ) {
                            PlayModeHero(
                                onSelectMode = { mode ->
                                    if (mode.isAvailable) {
                                        viewModel.onPlayModeSelected(mode.id)
                                        when (mode) {
                                            PlayMode.BlankCanvas -> onNavigateToBlankCanvas()
                                            PlayMode.Templates -> onNavigateToDrawings()
                                            PlayMode.Adventure -> onNavigateToAdventure()
                                        }
                                    } else {
                                        viewModel.onPlayModeUnavailableTapped(mode.id)
                                    }
                                },
                                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                            )
                        }
                    }

                    // Recent Paintings Carousel
                    if (state.recentPaintings.isNotEmpty()) {
                        item {
                            AnimatedVisibility(
                                visible = showRecentPaintings,
                                enter = slideInVertically(
                                    initialOffsetY = { -it / 2 },
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ) + fadeIn(animationSpec = tween(300))
                            ) {
                                RecentPaintingsCarousel(
                                    paintings = state.recentPaintings,
                                    allDrawings = state.allDrawings,
                                    onPaintingClick = onNavigateToPaintingDetail
                                )
                            }
                        }
                    }

                    // New Drawings Carousel
                    if (state.newDrawings.isNotEmpty()) {
                        item {
                            AnimatedVisibility(
                                visible = showNewDrawings,
                                enter = slideInVertically(
                                    initialOffsetY = { -it / 2 },
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ) + fadeIn(animationSpec = tween(300))
                            ) {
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
                    }

                    // Suggested Drawings Carousel
                    if (state.suggestedDrawings.isNotEmpty()) {
                        item {
                            AnimatedVisibility(
                                visible = showSuggestedDrawings,
                                enter = slideInVertically(
                                    initialOffsetY = { -it / 2 },
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ) + fadeIn(animationSpec = tween(300))
                            ) {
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
                    }

                    // Categories Grid
                    if (state.categories.isNotEmpty()) {
                        item {
                            AnimatedVisibility(
                                visible = showCategories,
                                enter = slideInVertically(
                                    initialOffsetY = { -it / 2 },
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ) + fadeIn(animationSpec = tween(300))
                            ) {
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
    }
}

@Composable
private fun HomeLoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CrayonLoadingIndicator(size = 80.dp)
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
            text = stringResource(R.string.error_oops),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )
        Text(
            text = stringResource(R.string.error_home_load_failed),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
