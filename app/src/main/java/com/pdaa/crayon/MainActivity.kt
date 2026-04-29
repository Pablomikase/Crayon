package com.pdaa.crayon

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.data.UserPreferencesDataSource
import com.pdaa.crayon.entity.BlankDrawing
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.asDrawing
import com.pdaa.crayon.notifications.NotificationPermissionManager
import com.pdaa.crayon.paintingcanvas.CanvasScreen
import com.pdaa.crayon.paintingdetail.PaintingDetailScreen
import com.pdaa.crayon.ui.Dashboard
import com.pdaa.crayon.ui.DashboardViewModel
import com.pdaa.crayon.ui.drawings.DrawingLoadingScreen
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController: NavHostController = rememberNavController()
            val dashboardViewModel: DashboardViewModel = koinViewModel()
            val startDestination = "dashboard"

            // Notification permission handling for first launch
            val notificationPermissionManager: NotificationPermissionManager = koinInject()
            val userPreferencesDataSource: UserPreferencesDataSource = koinInject()
            val analyticsManager: AnalyticsManager = koinInject()
            val coroutineScope = rememberCoroutineScope()
            var showFirstLaunchPermission by remember { mutableStateOf(false) }

            // Permission launcher
            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { _ ->
                // Regardless of result, mark first launch as completed
                coroutineScope.launch {
                    notificationPermissionManager.markFirstLaunchCompleted()
                }
            }

            // Check on first composition if we should show first launch dialog
            LaunchedEffect(Unit) {
                if (notificationPermissionManager.shouldShowFirstLaunchDialog()) {
                    val prefs = userPreferencesDataSource.getUserPreferences()
                    analyticsManager.logNotificationPermissionShown(
                        trigger = "first_launch",
                        saveCount = prefs.drawingSaveCount
                    )
                    showFirstLaunchPermission = true
                }
            }

            // Launch native dialog when flag is set
            LaunchedEffect(showFirstLaunchPermission) {
                if (showFirstLaunchPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    showFirstLaunchPermission = false
                }
            }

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
                        onNavigateToBlankCanvas = {
                            navController.navigate("canvas/blank")
                        },
                        // Adventure mode placeholder — wired in a future phase
                        onNavigateToAdventure = { },
                        selectedDrawingId = selectedDrawingId,
                        dashboardViewModel = dashboardViewModel
                    )
                }

                composable("canvas/blank") {
                    CanvasScreen(
                        drawing = BlankDrawing.create(),
                        onNavigateBack = { navController.popBackStack() }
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

                    // Capture the initial drawing ONCE - don't update when list changes
                    val initialDrawing = remember(drawingIndex) {
                        val drawingsListState = dashboardViewModel.drawingList.value
                        drawingsListState.data.getOrNull(drawingIndex)?.asDrawing()
                    }

                    when {
                        initialDrawing == null -> {
                            // No drawing found - navigate back
                            LaunchedEffect(Unit) {
                                navController.popBackStack()
                            }
                        }

                        initialDrawing.isLocal -> {
                            // Local drawing - go directly to canvas
                            CanvasScreen(
                                drawing = initialDrawing,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        else -> {
                            // Remote drawing - check if downloaded
                            val isDownloaded by produceState(initialValue = false, initialDrawing) {
                                value = dashboardViewModel.isDrawingDownloaded(initialDrawing)
                            }

                            // State to track if download completed in this session
                            var downloadedDrawing by remember(initialDrawing.id) { mutableStateOf<Drawing?>(null) }

                            when {
                                // Download completed - use updated drawing
                                downloadedDrawing != null -> {
                                    CanvasScreen(
                                        drawing = downloadedDrawing!!,
                                        onNavigateBack = { navController.popBackStack() }
                                    )
                                }

                                // Already downloaded - go directly to canvas
                                isDownloaded -> {
                                    CanvasScreen(
                                        drawing = initialDrawing,
                                        onNavigateBack = { navController.popBackStack() }
                                    )
                                }

                                // Not downloaded - show loading screen
                                else -> {
                                    DrawingLoadingScreen(
                                        drawing = initialDrawing,
                                        downloadManager = dashboardViewModel.downloadManager,
                                        onDownloadSuccess = { updatedDrawing ->
                                            // Store updated drawing and trigger recomposition
                                            downloadedDrawing = updatedDrawing
                                        },
                                        onDownloadError = {
                                            navController.popBackStack()
                                        },
                                        onNavigateBack = {
                                            navController.popBackStack()
                                        }
                                    )
                                }
                            }
                        }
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