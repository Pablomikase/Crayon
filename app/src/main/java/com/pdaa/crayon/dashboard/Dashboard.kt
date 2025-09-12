package com.pdaa.crayon.dashboard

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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pdaa.crayon.dashboard.bottomBarNavigation.DashboardBottomNavigation
import com.pdaa.crayon.dashboard.drawings.DrawingsCatalog
import com.pdaa.crayon.dashboard.paintings.PaintingsScreen
import com.pdaa.crayon.ui.theme.CrayonTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun Dashboard(
    modifier: Modifier = Modifier,
    onNavigateToDrawingDesk: () -> Unit,
    selectedDrawingIndex: MutableIntState
) {

    val dashboardViewModel = koinViewModel<DashboardViewModel>()
    val paintingsListState = dashboardViewModel.paintingList.value
    val drawingsListState = dashboardViewModel.drawingList.collectAsState().value

    var selectedScreen by remember { mutableStateOf(DashboardViewModel.SCREENS.first()) }

    CrayonTheme {
        Scaffold(
            bottomBar = {
                DashboardBottomNavigation(
                    screens = DashboardViewModel.SCREENS,
                    selectedScreen = selectedScreen,
                    onSelectDestination = {
                        selectedScreen = it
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
                        PaintingsScreen(modifier = Modifier, filteredList = paintingsListState.data)
                    }

                    DestinationNames.SETTINGS -> {

                    }
                }


            }
        }
    }
}