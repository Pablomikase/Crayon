package com.pdaa.crayon.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.home.HomeScreen
import com.pdaa.crayon.paintings.PaintingsScreen
import com.pdaa.crayon.paintings.PaintingsViewModel
import com.pdaa.crayon.ui.drawings.DrawingsCatalog
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

/**
 * Root composable for the dashboard. Hosts the bottom-nav / nav-rail / drawer
 * via [NavigationSuiteScaffold], which adapts the navigation surface to the
 * current window size class.
 *
 * Replaces the legacy [Dashboard] composable that used a fixed bottom-bar
 * Scaffold + an enum-driven tab switch. The selected tab state is preserved
 * across configuration changes via [rememberSaveable].
 */
@Composable
fun DashboardRoot(
    dashboardViewModel: DashboardViewModel,
    onNavigateToCanvas: (String) -> Unit,
    onNavigateToBlankCanvas: () -> Unit,
    onNavigateToPaintingDetail: (String) -> Unit,
    onNavigateToAdventure: () -> Unit,
    modifier: Modifier = Modifier
) {
    val drawingsListState by dashboardViewModel.drawingList.collectAsState()
    val analyticsManager: AnalyticsManager = koinInject()

    var selectedScreenName by rememberSaveable { mutableStateOf(DestinationNames.HOME) }
    var selectedDrawingId by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(selectedScreenName) {
        when (selectedScreenName) {
            DestinationNames.HOME -> analyticsManager.logHomeScreenOpened()
            DestinationNames.DRAWINGS -> analyticsManager.logDrawingsCatalogOpened()
            DestinationNames.PAINTINGS -> Unit
            DestinationNames.SETTINGS -> Unit
        }
    }

    CrayonTheme {
        NavigationSuiteScaffold(
            modifier = modifier,
            navigationSuiteItems = {
                DashboardViewModel.SCREENS.forEach { item ->
                    item(
                        selected = selectedScreenName == item.name,
                        onClick = { selectedScreenName = item.name },
                        icon = {
                            Image(
                                painter = painterResource(item.iconId),
                                contentDescription = null,
                                modifier = Modifier.size(28.dp)
                            )
                        },
                        label = { Text(stringResource(item.descriptionId)) }
                    )
                }
            }
        ) {
            Surface {
                when (selectedScreenName) {
                    DestinationNames.HOME -> {
                        HomeScreen(
                            onNavigateToCanvas = { drawingId ->
                                selectedDrawingId = drawingId
                                onNavigateToCanvas(drawingId)
                            },
                            onNavigateToPaintingDetail = onNavigateToPaintingDetail,
                            onNavigateToDrawings = {
                                selectedScreenName = DestinationNames.DRAWINGS
                            },
                            onNavigateToBlankCanvas = onNavigateToBlankCanvas,
                            onNavigateToAdventure = onNavigateToAdventure
                        )
                    }

                    DestinationNames.DRAWINGS -> {
                        DrawingsCatalog(
                            modifier = Modifier,
                            onNavigateToDrawingDesk = {
                                if (selectedDrawingId.isNotEmpty()) {
                                    onNavigateToCanvas(selectedDrawingId)
                                }
                            },
                            drawingsList = drawingsListState,
                            onDrawingClicked = { drawing ->
                                selectedDrawingId = drawing.id
                                dashboardViewModel.onDrawingSelected(drawing)
                            },
                            onCategoryToggle = { categoryKey ->
                                dashboardViewModel.toggleDrawingCategory(categoryKey)
                            },
                            onCategoryFilterToggle = { categoryId ->
                                dashboardViewModel.toggleCategoryFilter(categoryId)
                            },
                            selectedDrawingId = selectedDrawingId,
                            onFabPressedWithoutSelection = {
                                analyticsManager.logFabPressedWithoutDrawingSelected()
                            }
                        )
                    }

                    DestinationNames.PAINTINGS -> {
                        val paintingsViewModel: PaintingsViewModel = koinViewModel()
                        val paintingsState by paintingsViewModel.paintingList.collectAsState()

                        LaunchedEffect(Unit) {
                            val totalPaintings = paintingsState.data.sumOf { it.paintings.size }
                            analyticsManager.logPaintingsGalleryOpened(totalPaintings)
                        }

                        PaintingsScreen(
                            modifier = Modifier,
                            onPaintingClick = { paintingId ->
                                paintingsState.data
                                    .flatMap { it.paintings }
                                    .find { it.id == paintingId }
                                    ?.let { painting ->
                                        paintingsViewModel.onPaintingSelectedForDetail(painting)
                                    }
                                onNavigateToPaintingDetail(paintingId)
                            }
                        )
                    }

                    DestinationNames.SETTINGS -> Unit
                }
            }
        }
    }
}
