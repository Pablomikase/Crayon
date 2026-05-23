package com.pdaa.crayon.paintingcanvas

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.TopBarSaveButton
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanvasScreen(
    drawing: Drawing,
    onNavigateBack: () -> Unit,
    editorViewModel: EditorViewModel = koinViewModel { parametersOf(drawing) },
) {
    // Track canvas bounds for save functionality
    var canvasBounds by remember { mutableStateOf<Rect?>(null) }

    // Observe save-related states
    val isSaving by editorViewModel.isSaving.collectAsState()
    val showSuccessAnimation by editorViewModel.showSuccessAnimation.collectAsState()
    val uiState by editorViewModel.uiState.collectAsState()

    // Observe notification permission dialog state
    val showNotificationDialog by editorViewModel.showNotificationPermissionDialog.collectAsState()

    // Permission launcher for notifications (Android 13+)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        Timber.d("POST_NOTIFICATIONS permission granted: $granted")
        editorViewModel.dismissNotificationPermissionDialog()
    }

    // Launch native permission dialog directly when triggered (Android 13+)
    LaunchedEffect(showNotificationDialog) {
        if (showNotificationDialog && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            editorViewModel.dismissNotificationPermissionDialog()
        }
    }

    CrayonTheme {
        Scaffold(
            contentWindowInsets = WindowInsets.systemBars,
            topBar = {
                TopAppBar(
                    title = { },
                    navigationIcon = {
                        Surface(
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .size(48.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            onClick = onNavigateBack,
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(
                                        id = com.pdaa.crayon.ui.common.R.string.go_back_button_description,
                                    ),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    },
                    actions = {
                        MirrorToggleButton(
                            isActive = uiState.isMirrorMode,
                            onClick = {
                                editorViewModel.handleEvent(
                                    EditorEvent.ToggleMirror(!uiState.isMirrorMode),
                                )
                            },
                        )
                        TopBarSaveButton(
                            onClick = {
                                canvasBounds?.let { bounds ->
                                    editorViewModel.savePaint(
                                        canvasWidth = bounds.width.toInt(),
                                        canvasHeight = bounds.height.toInt(),
                                    )
                                }
                            },
                            isSaving = isSaving,
                            showSuccessAnimation = showSuccessAnimation,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors().copy(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                )
            },
        ) { paddingValues ->
            Surface(
                modifier = Modifier
                    .fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                DrawingDesk(
                    modifier = Modifier.padding(paddingValues),
                    drawing = drawing,
                    onCanvasBoundsChanged = { bounds ->
                        canvasBounds = bounds
                    },
                )
            }
        }
    }
}
