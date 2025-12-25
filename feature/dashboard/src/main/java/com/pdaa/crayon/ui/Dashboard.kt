package com.pdaa.crayon.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.home.HomeScreen
import com.pdaa.crayon.ui.bottomBarNavigation.DashboardBottomNavigation
import com.pdaa.crayon.ui.drawings.DrawingsCatalog
import com.pdaa.crayon.paintings.PaintingsScreen

@Composable
fun Dashboard(
    modifier: Modifier = Modifier,
    onNavigateToDrawingDesk: () -> Unit,
    onNavigateToPaintingDetail: (String) -> Unit = {},
    selectedDrawingId: MutableState<String>,
    dashboardViewModel : DashboardViewModel
) {


    val drawingsListState by dashboardViewModel.drawingList.collectAsState()

    var selectedScreenName by rememberSaveable { mutableStateOf(DestinationNames.HOME) }
    val selectedScreen = DashboardViewModel.SCREENS.first { it.name == selectedScreenName }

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
            contentWindowInsets  = WindowInsets.navigationBars
            ) { paddingValues ->
            Surface(
                modifier = modifier.padding(paddingValues),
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
                            }
                        )
                    }

                    DestinationNames.DRAWINGS -> {
                        DrawingsCatalog(
                            modifier = Modifier,
                            onNavigateToDrawingDesk = onNavigateToDrawingDesk,
                            drawingsList = drawingsListState,
                            onDrawingClicked = { drawing ->
                                selectedDrawingId.value = drawing.id
                            },
                            onCategoryToggle = { categoryKey ->
                                dashboardViewModel.toggleDrawingCategory(categoryKey)
                            },
                            selectedDrawingId = selectedDrawingId.value
                        )
                    }

                    DestinationNames.PAINTINGS -> {
                        PaintingsScreen(
                            modifier = Modifier,
                            onPaintingClick = onNavigateToPaintingDetail
                        )
                    }

                    DestinationNames.SETTINGS -> {

                    }
                }


            }
        }
    }
}