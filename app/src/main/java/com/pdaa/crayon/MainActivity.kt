package com.pdaa.crayon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pdaa.crayon.entity.asDrawing
import com.pdaa.crayon.paintingcanvas.CanvasScreen
import com.pdaa.crayon.paintingdetail.PaintingDetailScreen
import com.pdaa.crayon.ui.Dashboard
import com.pdaa.crayon.ui.DashboardViewModel
import org.koin.androidx.compose.koinViewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController: NavHostController = rememberNavController()
            val dashboardViewModel: DashboardViewModel = koinViewModel()
            val startDestination = "dashboard"

            NavHost(
                modifier = Modifier,
                navController = navController,
                startDestination = startDestination
            ) {
                composable("dashboard") {
                    val selectedDrawingId = rememberSaveable { mutableStateOf("") }

                    Dashboard(
                        onNavigateToDrawingDesk = {
                            // Convert ID to index for navigation compatibility
                            val drawingsListState = dashboardViewModel.drawingList.value
                            val drawingIndex = drawingsListState.data.indexOfFirst { it.id == selectedDrawingId.value }
                            if (drawingIndex != -1) {
                                navController.navigate("canvas/$drawingIndex")
                            }
                        },
                        onNavigateToPaintingDetail = { paintingId ->
                            navController.navigate("painting/$paintingId")
                        },
                        selectedDrawingId = selectedDrawingId,
                        dashboardViewModel = dashboardViewModel
                    )
                }

                composable(
                    route = "canvas/{drawingIndex}",
                    arguments = listOf(
                        navArgument("drawingIndex") {
                            type = NavType.IntType
                            defaultValue = 0
                        }
                    )
                ) { backStackEntry ->
                    val drawingIndex = backStackEntry.arguments?.getInt("drawingIndex") ?: 0
                    val drawingsListState = dashboardViewModel.drawingList.collectAsState().value
                    val drawings = drawingsListState.data
                    val drawing = drawings.getOrNull(drawingIndex) ?: drawings.firstOrNull()

                    drawing?.let {
                        CanvasScreen(
                            drawing = it.asDrawing(),
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }

                composable(
                    route = "painting/{paintingId}",
                    arguments = listOf(
                        navArgument("paintingId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val paintingId = backStackEntry.arguments?.getString("paintingId") ?: ""

                    PaintingDetailScreen(
                        paintingId = paintingId,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }

}