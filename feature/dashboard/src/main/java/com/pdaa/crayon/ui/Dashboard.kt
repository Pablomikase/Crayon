package com.pdaa.crayon.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.ui.bottomBarNavigation.DashboardBottomNavigation
import com.pdaa.crayon.ui.drawings.DrawingsCatalog
import com.pdaa.crayon.paintings.PaintingsScreen

@Composable
fun Dashboard(
    modifier: Modifier = Modifier,
    onNavigateToDrawingDesk: () -> Unit,
    onNavigateToPaintingDetail: (String) -> Unit = {},
    selectedDrawingIndex: MutableIntState,
    dashboardViewModel : DashboardViewModel
) {


    val drawingsListState by dashboardViewModel.drawingList.collectAsState()

    var selectedScreenName by rememberSaveable { mutableStateOf(DestinationNames.DRAWINGS) }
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
                    DestinationNames.DRAWINGS -> {
                        DrawingsCatalog(
                            modifier = Modifier,
                            onNavigateToDrawingDesk = onNavigateToDrawingDesk,
                            drawingsList = drawingsListState,
                            onDrawingClicked = {
                                selectedDrawingIndex.intValue = drawingsListState.data.indexOf(it)
                            },
                            selectedDrawingIndex = selectedDrawingIndex.intValue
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