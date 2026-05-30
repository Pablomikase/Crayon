package com.pdaa.crayon.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldLayout
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.common.forceupdate.ForceUpdateDialog
import com.pdaa.crayon.common.forceupdate.ForceUpdateState
import com.pdaa.crayon.common.forceupdate.ForceUpdateViewModel
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.common.utils.PlayStoreLauncher
import com.pdaa.crayon.home.HomeScreen
import com.pdaa.crayon.paintings.PaintingsScreen
import com.pdaa.crayon.paintings.PaintingsViewModel
import com.pdaa.crayon.parents.ParentsScreen
import com.pdaa.crayon.parents.ParentsViewModel
import com.pdaa.crayon.ui.drawings.DrawingsCatalog
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

/**
 * Root composable for the dashboard. Hosts the bottom-nav / nav-rail / drawer
 * via [NavigationSuiteScaffoldLayout], which adapts the navigation surface to the
 * current window size class.
 *
 * Rail and Drawer items are vertically centred using the Spacer weight pattern.
 * Tab switching uses a fade-through AnimatedContent transition.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun DashboardRoot(
    dashboardViewModel: DashboardViewModel,
    onNavigateToCanvas: (String) -> Unit,
    onNavigateToBlankCanvas: () -> Unit,
    onNavigateToPaintingDetail: (String) -> Unit,
    onNavigateToAdventure: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val drawingsListState by dashboardViewModel.drawingList.collectAsState()
    val analyticsManager: AnalyticsManager = koinInject()
    val forceUpdateViewModel: ForceUpdateViewModel = koinViewModel()
    val forceUpdateState by forceUpdateViewModel.state.collectAsState()

    var selectedScreenName by rememberSaveable { mutableStateOf(DestinationNames.HOME) }
    var selectedDrawingId by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(selectedScreenName) {
        when (selectedScreenName) {
            DestinationNames.HOME -> analyticsManager.logHomeScreenOpened()
            DestinationNames.DRAWINGS -> analyticsManager.logDrawingsCatalogOpened()
            DestinationNames.PAINTINGS -> Unit
            DestinationNames.PARENTS -> analyticsManager.logParentsTabSelected()
        }
    }

    val adaptiveInfo = currentWindowAdaptiveInfo()
    val layoutType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)

    CrayonTheme {
        NavigationSuiteScaffoldLayout(
            layoutType = layoutType,
            navigationSuite = {
                CrayonNavigationSuite(
                    layoutType = layoutType,
                    selected = selectedScreenName,
                    onSelect = { selectedScreenName = it },
                )
            },
        ) {
            Surface {
                AnimatedContent(
                    targetState = selectedScreenName,
                    transitionSpec = {
                        (
                            fadeIn(
                                animationSpec = tween(
                                    CrayonAnimations.TAB_SWITCH_FADE_IN_MS,
                                    delayMillis = CrayonAnimations.TAB_SWITCH_FADE_IN_DELAY_MS,
                                ),
                            ) +
                                slideInVertically(
                                    animationSpec = tween(
                                        CrayonAnimations.TAB_SWITCH_FADE_IN_MS,
                                        delayMillis = CrayonAnimations.TAB_SWITCH_FADE_IN_DELAY_MS,
                                    ),
                                    initialOffsetY = { it / 16 },
                                )
                            ).togetherWith(fadeOut(animationSpec = tween(CrayonAnimations.TAB_SWITCH_FADE_OUT_MS)))
                    },
                    label = "DashboardTabSwitch",
                ) { tab ->
                    when (tab) {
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
                                onNavigateToAdventure = onNavigateToAdventure,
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
                                },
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
                                },
                            )
                        }

                        DestinationNames.PARENTS -> {
                            val parentsViewModel: ParentsViewModel = koinViewModel()
                            ParentsScreen(
                                onGateShow = { analyticsManager.logParentGateShown() },
                                onGateFail = { analyticsManager.logParentGateFailed() },
                                onGatePassWithAttempts = { attempts ->
                                    analyticsManager.logParentGatePassed(attempts)
                                },
                                viewModel = parentsViewModel,
                            )
                        }
                    }
                }
            }
        }

        if (forceUpdateState is ForceUpdateState.Required) {
            val context = LocalContext.current
            ForceUpdateDialog(
                onUpdate = {
                    forceUpdateViewModel.onUpdateClicked()
                    PlayStoreLauncher.open(context, context.packageName)
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun CrayonNavigationSuite(
    layoutType: NavigationSuiteType,
    selected: DestinationNames,
    onSelect: (DestinationNames) -> Unit,
) {
    when (layoutType) {
        NavigationSuiteType.NavigationBar -> {
            NavigationBar {
                DashboardViewModel.SCREENS.forEach { item ->
                    NavigationBarItem(
                        selected = selected == item.name,
                        onClick = { onSelect(item.name) },
                        icon = {
                            Image(
                                painterResource(item.iconId),
                                contentDescription = stringResource(item.descriptionId),
                                modifier = Modifier.size(28.dp),
                            )
                        },
                    )
                }
            }
        }
        NavigationSuiteType.NavigationRail -> {
            NavigationRail {
                Spacer(Modifier.weight(1f))
                DashboardViewModel.SCREENS.forEach { item ->
                    NavigationRailItem(
                        selected = selected == item.name,
                        onClick = { onSelect(item.name) },
                        icon = {
                            Image(
                                painterResource(item.iconId),
                                contentDescription = stringResource(item.descriptionId),
                                modifier = Modifier.size(28.dp),
                            )
                        },
                    )
                }
                Spacer(Modifier.weight(1f))
            }
        }
        NavigationSuiteType.NavigationDrawer -> {
            PermanentDrawerSheet {
                Spacer(Modifier.weight(1f))
                DashboardViewModel.SCREENS.forEach { item ->
                    NavigationDrawerItem(
                        selected = selected == item.name,
                        onClick = { onSelect(item.name) },
                        icon = { Image(painterResource(item.iconId), null, Modifier.size(28.dp)) },
                        label = { Text(stringResource(item.descriptionId)) },
                    )
                }
                Spacer(Modifier.weight(1f))
            }
        }
        else -> Unit
    }
}
