package com.pdaa.crayon.paintingdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pdaa.crayon.common.components.CrayonLoadingIndicator
import com.pdaa.crayon.common.components.StateIcon
import com.pdaa.crayon.common.theme.CrayonIconSizes
import com.pdaa.crayon.common.theme.CrayonSpacing
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.common.utils.CanvasConstants
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import java.io.File
import com.pdaa.crayon.ui.common.R as CommonR

/**
 * Painting detail screen showing a single painting in full view.
 *
 * Renders with its own [TopAppBar] when [showTopBar] is `true` (default,
 * standalone fullscreen mode). When embedded as the detail pane of a
 * list-detail scaffold, pass `showTopBar = false` so the parent scaffold
 * provides framing — a delete-action FAB is shown in that mode instead.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaintingDetailScreen(
    paintingId: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    showTopBar: Boolean = true,
    viewModel: PaintingDetailViewModel = koinViewModel { parametersOf(paintingId) },
) {
    val state by viewModel.paintingState.collectAsState()

    CrayonTheme {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars),
            topBar = {
                if (showTopBar) {
                    TopAppBar(
                        title = { },
                        navigationIcon = {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.navigate_back_description),
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = { viewModel.showDeleteConfirmation() }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.delete_painting_description),
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                        ),
                    )
                }
            },
            floatingActionButton = {
                if (!showTopBar) {
                    androidx.compose.material3.FloatingActionButton(
                        onClick = { viewModel.showDeleteConfirmation() },
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.delete_painting_description),
                        )
                    }
                }
            },
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(CanvasConstants.CANVAS_BACKGROUND_COLOR),
            ) {
                when (val currentState = state) {
                    is PaintingDetailState.Loading -> {
                        CrayonLoadingIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            size = 64.dp,
                        )
                    }

                    is PaintingDetailState.Error -> {
                        Text(
                            text = currentState.message,
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }

                    is PaintingDetailState.Success -> {
                        AsyncImage(
                            model = File(currentState.painting.path),
                            contentDescription = currentState.painting.displayName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.Center,
                        )
                    }
                }
            }

            // Delete confirmation overlay
            if (viewModel.showDeleteConfirmation.collectAsState().value) {
                DeleteConfirmationOverlay(
                    onConfirm = {
                        viewModel.deletePainting()
                    },
                    onCancel = {
                        viewModel.hideDeleteConfirmation()
                    },
                )
            }

            // Success feedback overlay
            if (viewModel.deleteSuccess.collectAsState().value) {
                DeleteSuccessOverlay(
                    onDismiss = onNavigateBack, // Navigate back after success
                )
            }

            // Error feedback overlay
            if (viewModel.showDeleteError.collectAsState().value) {
                DeleteErrorOverlay(message = stringResource(CommonR.string.error_oops))
            }
        }
    }
}

/**
 * Delete confirmation overlay with trash can icon and two action buttons
 */
@Composable
private fun DeleteConfirmationOverlay(onConfirm: () -> Unit, onCancel: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f))
            .clickable { onCancel() }, // Tap outside to cancel
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .padding(CrayonSpacing.xl)
                .clickable(enabled = false) { }, // Prevent clicks from propagating to background
        ) {
            Column(
                modifier = Modifier.padding(CrayonSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(CrayonSpacing.lg),
            ) {
                StateIcon(
                    imageVector = Icons.Default.Delete,
                    tint = MaterialTheme.colorScheme.error,
                )

                // Optional minimal text
                Text(
                    text = stringResource(R.string.delete_confirmation_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )

                // Action buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(CrayonSpacing.md),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // Cancel button
                    Button(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.navigate_back_description),
                            modifier = Modifier.size(CrayonIconSizes.actionIcon),
                        )
                    }

                    // Confirm button
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                        ),
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.delete_painting_description),
                            modifier = Modifier.size(CrayonIconSizes.actionIcon),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Success overlay shown after painting is deleted
 * Auto-navigates back after 1 second
 */
@Composable
private fun DeleteSuccessOverlay(onDismiss: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1000) // Wait 1 second
        onDismiss() // Navigate back
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.3f))
            .clickable(enabled = false) { },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(200.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
                    shape = CircleShape,
                )
                .wrapContentSize(Alignment.Center),
        )
    }
}

/**
 * Error overlay shown if deletion fails
 * Auto-dismisses after 3 seconds
 */
@Composable
private fun DeleteErrorOverlay(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 80.dp), // structural: error overlay position
        contentAlignment = Alignment.TopCenter,
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.errorContainer,
            tonalElevation = 4.dp,
            modifier = Modifier.padding(CrayonSpacing.md),
        ) {
            Row(
                modifier = Modifier.padding(CrayonSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CrayonSpacing.xs),
            ) {
                Text(
                    text = message,
                    fontSize = CrayonIconSizes.section,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
    }
}
