package com.pdaa.crayon.paintings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.components.StateIcon
import com.pdaa.crayon.paintingdetail.PaintingDetailScreen
import kotlinx.coroutines.launch

/**
 * Adaptive list-detail host that pairs the paintings gallery with the detail view.
 *
 * - In compact widths: the user navigates between list and detail like before.
 * - In medium / expanded widths: both panes are visible side-by-side.
 *
 * The selected painting id is held by the scaffold navigator and propagated to
 * [PaintingDetailScreen] via a `key(...)` block so its Koin VM is recreated
 * each time the selection changes.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun PaintingsListDetailScreen(initialSelection: String?, onNavigateBack: () -> Unit, modifier: Modifier = Modifier) {
    val navigator = rememberListDetailPaneScaffoldNavigator<String>()
    val scope = rememberCoroutineScope()

    LaunchedEffect(initialSelection) {
        if (initialSelection != null) {
            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, initialSelection)
        }
    }

    BackHandler(enabled = navigator.canNavigateBack()) {
        scope.launch { navigator.navigateBack() }
    }

    val detailExpandedAlongList =
        navigator.scaffoldValue.primary == PaneAdaptedValue.Expanded &&
            navigator.scaffoldValue.secondary == PaneAdaptedValue.Expanded

    ListDetailPaneScaffold(
        modifier = modifier.fillMaxSize(),
        directive = navigator.scaffoldDirective,
        value = navigator.scaffoldValue,
        listPane = {
            AnimatedPane {
                PaintingsScreen(
                    onPaintingClick = { id ->
                        scope.launch {
                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id)
                        }
                    },
                )
            }
        },
        detailPane = {
            AnimatedPane {
                val selectedId = navigator.currentDestination?.contentKey
                if (selectedId != null) {
                    key(selectedId) {
                        PaintingDetailScreen(
                            paintingId = selectedId,
                            onNavigateBack = {
                                if (detailExpandedAlongList) {
                                    // Both panes visible: clear detail selection.
                                    scope.launch { navigator.navigateBack() }
                                } else {
                                    onNavigateBack()
                                }
                            },
                            showTopBar = !detailExpandedAlongList,
                        )
                    }
                } else {
                    PaintingDetailEmptyState()
                }
            }
        },
    )
}

@Composable
private fun PaintingDetailEmptyState() {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StateIcon(imageVector = Icons.Default.Brush)
            Text(
                text = stringResource(R.string.painting_detail_empty_state_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}
