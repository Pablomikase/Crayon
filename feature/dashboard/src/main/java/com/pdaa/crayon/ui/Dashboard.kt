package com.pdaa.crayon.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.home.HomeScreen
import com.pdaa.crayon.ui.bottomBarNavigation.DashboardBottomNavigation
import com.pdaa.crayon.ui.drawings.DrawingsCatalog
import com.pdaa.crayon.paintings.PaintingsScreen
import com.pdaa.crayon.paintings.PaintingsViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun Dashboard(
    modifier: Modifier = Modifier,
    onNavigateToDrawingDesk: () -> Unit,
    onNavigateToPaintingDetail: (String) -> Unit = {},
    onNavigateToBlankCanvas: () -> Unit = {},
    onNavigateToAdventure: () -> Unit = {},
    selectedDrawingId: MutableState<String>,
    dashboardViewModel : DashboardViewModel
) {


    val drawingsListState by dashboardViewModel.drawingList.collectAsState()
    val analyticsManager: AnalyticsManager = koinInject()

    var selectedScreenName by rememberSaveable { mutableStateOf(DestinationNames.HOME) }
    val selectedScreen = DashboardViewModel.SCREENS.first { it.name == selectedScreenName }

    // Track screen navigation when tab changes
    LaunchedEffect(selectedScreenName) {
        when (selectedScreenName) {
            DestinationNames.HOME -> {
                analyticsManager.logHomeScreenOpened()
            }
            DestinationNames.DRAWINGS -> {
                analyticsManager.logDrawingsCatalogOpened()
            }
            DestinationNames.PAINTINGS -> {
                // We'll track this with actual painting count when the state loads
            }
            DestinationNames.SETTINGS -> {
                // No analytics for settings yet
            }
        }
    }

    CrayonTheme {
        Scaffold(
            bottomBar = {
                DashboardBottomNavigation(
                    screens = DashboardViewModel.SCREENS,
                    selectedScreen = selectedScreen,
                    onSelectDestination = {
                        selectedScreenName = it.name
                    }

                )
            },
            contentWindowInsets  = WindowInsets(0, 0, 0, 0)
            ) {
            Surface(
                modifier = modifier,
            ) {

                when (selectedScreen.name) {
                    DestinationNames.HOME -> {
                        HomeScreen(
                            onNavigateToCanvas = { drawingIndex ->
                                // Convert index to ID for HomeScreen compatibility
                                val drawing = drawingsListState.data.getOrNull(drawingIndex)
                                drawing?.let { selectedDrawingId.value = it.id }
                                onNavigateToDrawingDesk()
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
                            onNavigateToDrawingDesk = onNavigateToDrawingDesk,
                            drawingsList = drawingsListState,
                            onDrawingClicked = { drawing ->
                                selectedDrawingId.value = drawing.id
                                dashboardViewModel.onDrawingSelected(drawing)
                            },
                            onCategoryToggle = { categoryKey ->
                                dashboardViewModel.toggleDrawingCategory(categoryKey)
                            },
                            onCategoryFilterToggle = { categoryId ->
                                dashboardViewModel.toggleCategoryFilter(categoryId)
                            },
                            selectedDrawingId = selectedDrawingId.value,
                            onFabPressedWithoutSelection = {
                                analyticsManager.logFabPressedWithoutDrawingSelected()
                            }
                        )
                    }

                    DestinationNames.PAINTINGS -> {
                        val paintingsViewModel: PaintingsViewModel = koinViewModel()
                        val paintingsState by paintingsViewModel.paintingList.collectAsState()

                        // Track paintings gallery opened once when tab is selected
                        // Uses Unit as key so it triggers once per navigation to this tab
                        LaunchedEffect(Unit) {
                            val totalPaintings = paintingsState.data.sumOf { it.paintings.size }
                            analyticsManager.logPaintingsGalleryOpened(totalPaintings)
                        }

                        PaintingsScreen(
                            modifier = Modifier,
                            onPaintingClick = { paintingId ->
                                // Find painting and track analytics
                                paintingsState.data
                                    .flatMap { it.paintings }
                                    .find { it.id == paintingId }
                                    ?.let { painting ->
                                        paintingsViewModel.onPaintingSelectedForDetail(painting)
                                    }

                                // Navigate to detail
                                onNavigateToPaintingDetail(paintingId)
                            }
                        )
                    }

                    DestinationNames.SETTINGS -> {

                    }
                }


            }
        }
    }
}