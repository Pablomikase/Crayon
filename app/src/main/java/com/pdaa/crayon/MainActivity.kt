package com.pdaa.crayon

import android.Manifest
import android.content.Intent
import android.net.Uri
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
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.common.navigation.CanvasKey
import com.pdaa.crayon.common.navigation.DashboardKey
import com.pdaa.crayon.common.navigation.PaintingsListDetailKey
import com.pdaa.crayon.data.UserPreferencesDataSource
import com.pdaa.crayon.entity.BlankDrawing
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.asDrawing
import com.pdaa.crayon.notifications.NotificationPermissionManager
import com.pdaa.crayon.notifications.NotificationRouter
import com.pdaa.crayon.notifications.ParsedRoute
import com.pdaa.crayon.paintingcanvas.CanvasScreen
import com.pdaa.crayon.paintings.PaintingsListDetailScreen
import com.pdaa.crayon.ui.DashboardRoot
import com.pdaa.crayon.ui.DashboardViewModel
import com.pdaa.crayon.ui.drawings.DrawingLoadingScreen
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import timber.log.Timber

class MainActivity : ComponentActivity() {

    // Routes arriving from FCM deep-link taps. Set in onCreate (from the
    // launch intent) and in onNewIntent (when the app was already running).
    // The Compose side observes this and pushes the corresponding NavKey.
    private val pendingRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingRoute.value = intent?.getStringExtra(NotificationRouter.EXTRA_ROUTE)
        Timber.d("MainActivity.onCreate pendingRoute=${pendingRoute.value}")

        setContent {
            val dashboardViewModel: DashboardViewModel = koinViewModel()
            val backStack = rememberNavBackStack(DashboardKey)

            // Notification permission handling for first launch
            val notificationPermissionManager: NotificationPermissionManager = koinInject()
            val userPreferencesDataSource: UserPreferencesDataSource = koinInject()
            val analyticsManager: AnalyticsManager = koinInject()
            val coroutineScope = rememberCoroutineScope()
            var showFirstLaunchPermission by remember { mutableStateOf(false) }

            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission(),
            ) { _ ->
                coroutineScope.launch {
                    notificationPermissionManager.markFirstLaunchCompleted()
                }
            }

            LaunchedEffect(Unit) {
                if (notificationPermissionManager.shouldShowFirstLaunchDialog()) {
                    val prefs = userPreferencesDataSource.getUserPreferences()
                    analyticsManager.logNotificationPermissionShown(
                        trigger = "first_launch",
                        saveCount = prefs.drawingSaveCount,
                    )
                    showFirstLaunchPermission = true
                }
            }

            LaunchedEffect(showFirstLaunchPermission) {
                if (showFirstLaunchPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    showFirstLaunchPermission = false
                }
            }

            // Apply pending deep link route, if any.
            val routeValue = pendingRoute.value
            LaunchedEffect(routeValue) {
                if (routeValue == null) return@LaunchedEffect
                val parsed = NotificationRouter.parse(routeValue)
                Timber.d("Deep link route='$routeValue' parsed=$parsed")
                pendingRoute.value = null
                when (parsed) {
                    null, ParsedRoute.Home -> Unit // already at Dashboard
                    ParsedRoute.PlayStore -> openPlayStore()
                    is ParsedRoute.Drawing -> {
                        val target = CanvasKey(parsed.drawingId)
                        if (backStack.lastOrNull() != target) backStack.add(target)
                    }
                    is ParsedRoute.Category -> {
                        // No dedicated CategoryKey yet — fall back to Dashboard.
                        // When a CategoryKey is added, route directly here.
                        Timber.d("category/${parsed.categoryId} → Dashboard (no category screen yet)")
                    }
                }
            }

            val safePopBack: () -> Unit = {
                if (backStack.size > 1) backStack.removeLastOrNull()
            }

            NavDisplay(
                backStack = backStack,
                onBack = { if (backStack.size > 1) backStack.removeLastOrNull() else finish() },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<DashboardKey> {
                        DashboardRoot(
                            dashboardViewModel = dashboardViewModel,
                            onNavigateToCanvas = { drawingId ->
                                backStack.add(CanvasKey(drawingId))
                            },
                            onNavigateToBlankCanvas = {
                                backStack.add(CanvasKey(null))
                            },
                            onNavigateToPaintingDetail = { paintingId ->
                                backStack.add(PaintingsListDetailKey(initialPaintingId = paintingId))
                            },
                            onNavigateToAdventure = { },
                        )
                    }

                    entry<CanvasKey> { key ->
                        CanvasEntry(
                            drawingId = key.drawingId,
                            dashboardViewModel = dashboardViewModel,
                            onNavigateBack = safePopBack,
                        )
                    }

                    entry<PaintingsListDetailKey> { key ->
                        PaintingsListDetailScreen(
                            initialSelection = key.initialPaintingId,
                            onNavigateBack = safePopBack,
                        )
                    }
                },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val route = intent.getStringExtra(NotificationRouter.EXTRA_ROUTE)
        Timber.d("MainActivity.onNewIntent route=$route")
        if (route != null) pendingRoute.value = route
    }

    private fun openPlayStore() {
        val uri = Uri.parse("market://details?id=$packageName")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$packageName"),
                ).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK },
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun CanvasEntry(drawingId: String?, dashboardViewModel: DashboardViewModel, onNavigateBack: () -> Unit) {
    if (drawingId == null) {
        CanvasScreen(
            drawing = BlankDrawing.create(),
            onNavigateBack = onNavigateBack,
        )
        return
    }

    // Resolve Drawing by ID once — don't track list mutations after entry.
    val initialDrawing: Drawing? = remember(drawingId) {
        dashboardViewModel.drawingList.value.data
            .firstOrNull { it.id == drawingId }
            ?.asDrawing()
    }

    when {
        initialDrawing == null -> {
            LaunchedEffect(Unit) { onNavigateBack() }
        }

        initialDrawing.isLocal -> {
            CanvasScreen(drawing = initialDrawing, onNavigateBack = onNavigateBack)
        }

        else -> {
            val isDownloaded by produceState(initialValue = false, initialDrawing) {
                value = dashboardViewModel.isDrawingDownloaded(initialDrawing)
            }
            var downloadedDrawing by remember(initialDrawing.id) { mutableStateOf<Drawing?>(null) }

            when {
                downloadedDrawing != null -> {
                    CanvasScreen(
                        drawing = downloadedDrawing!!,
                        onNavigateBack = onNavigateBack,
                    )
                }

                isDownloaded -> {
                    CanvasScreen(drawing = initialDrawing, onNavigateBack = onNavigateBack)
                }

                else -> {
                    DrawingLoadingScreen(
                        drawing = initialDrawing,
                        downloadManager = dashboardViewModel.downloadManager,
                        onDownloadSuccess = { updatedDrawing ->
                            downloadedDrawing = updatedDrawing
                        },
                        onDownloadError = onNavigateBack,
                        onNavigateBack = onNavigateBack,
                    )
                }
            }
        }
    }
}
