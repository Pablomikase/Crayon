package com.pdaa.crayon.paintingcanvas


import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeGestures
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.pdaa.crayon.common.utils.AspectRatioConstants
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.paintcreator.PaintCreator
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.ColorPickerFAB
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.DrawingConfigurationOption
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.EraserButton
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.RedoButton
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.SavePaintButton
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.SelectThicknessButton
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.ToolConfiguratorBottomSheet
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.UndoButton
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawingDesk(
    modifier: Modifier = Modifier
) {

    val viewModel: EditorViewModel = koinViewModel()
    val bottomSheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }
    var toolConfigurationParameter by remember { mutableStateOf(DrawingConfigurationOption.COLOR) }
    var sliderPosition by remember { mutableFloatStateOf(20f) }

    // Magnifier state
    var currentTouchPosition by remember { mutableStateOf<androidx.compose.ui.geometry.Offset?>(null) }
    var isActivelyDrawing by remember { mutableStateOf(false) }
    var showMagnifier by remember { mutableStateOf(false) }


    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        var composableBounds by remember { mutableStateOf<Rect?>(null) }
        val uiState = viewModel.uiState.collectAsState().value

        // Magnifier - space always reserved, appears on touch with animation
        // Only show magnifier for local drawings (remote drawings don't have sourceId)
        composableBounds?.let { bounds ->
            viewModel.drawing.sourceId?.let { sourceId ->
                val magnifierAlpha by animateFloatAsState(
                    targetValue = if (showMagnifier) 1f else 0f,
                    animationSpec = tween(durationMillis = if (showMagnifier) 300 else 200),
                    label = "magnifierAlpha"
                )
                val magnifierScale by animateFloatAsState(
                    targetValue = if (showMagnifier) 1f else 0.8f,
                    animationSpec = if (showMagnifier) {
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    } else {
                        tween(durationMillis = 200)
                    },
                    label = "magnifierScale"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    com.pdaa.crayon.paintingcanvas.magnifier.MagnifierView(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = magnifierAlpha
                                scaleX = magnifierScale
                                scaleY = magnifierScale
                            },
                        touchPosition = currentTouchPosition,
                        canvasBounds = Rect(0f, 0f, bounds.width, bounds.height),
                        drawingObjects = uiState.drawingObjects,
                        currentPath = uiState.currentDrawingPath,
                        brushThickness = uiState.brushConfiguration.thickness,
                        brushColor = uiState.brushConfiguration.color,
                        pathVersion = uiState.pathVersion,
                        drawingSourceId = sourceId,
                        drawingName = viewModel.drawing.name,
                        isActivelyDrawing = isActivelyDrawing
                    )
                }
            }
        }

        // Auto-hide magnifier after 1.5s when drawing stops
        LaunchedEffect(isActivelyDrawing) {
            if (!isActivelyDrawing && showMagnifier) {
                delay(1500)
                showMagnifier = false
            }
        }

        // Canvas area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            PaintCreator(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .aspectRatio(AspectRatioConstants.PORTRAIT_4_5)
                .padding(WindowInsets.safeGestures.asPaddingValues())
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = 4.dp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(16.dp)
                )
                .onGloballyPositioned {
                    composableBounds = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        it.boundsInWindow()
                    } else {
                        it.boundsInRoot()
                    }
                },
            state = viewModel.uiState.collectAsState().value,
            handleEvent = viewModel::handleEvent,
            onDrawingStart = { position ->
                currentTouchPosition = position
                isActivelyDrawing = true
                showMagnifier = true
            },
            onDrawingMove = { position ->
                currentTouchPosition = position
            },
            onDrawingEnd = {
                isActivelyDrawing = false
                // Keep currentTouchPosition to maintain magnifier at last position
            }
        )

            val isToolbarVisible = viewModel.bottomBarState.collectAsState().value

            // Success animation overlay
            if (viewModel.showSuccessAnimation.collectAsState().value) {
                SuccessAnimationOverlay()
            }

            // Error overlay
            viewModel.saveError.collectAsState().value?.let { errorMessage ->
                ErrorOverlay(message = errorMessage)
            }

            // Bottom toolbar
            if (isToolbarVisible) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding())
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Toolbar with tools
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UndoButton(onClick = { viewModel.handleEvent(EditorEvent.Undo) })

                            RedoButton(
                                onClick = { viewModel.handleEvent(EditorEvent.Redo) },
                                enabled = uiState.redoStack.isNotEmpty()
                            )

                            EraserButton(
                                onClick = { viewModel.handleEvent(EditorEvent.ToggleEraser(!uiState.isEraserMode)) },
                                isActive = uiState.isEraserMode
                            )

                            SelectThicknessButton {
                                toolConfigurationParameter = DrawingConfigurationOption.THICKNESS
                                showBottomSheet = true
                            }

                            SavePaintButton(
                                modifier = Modifier,
                                onClick = {
                                    composableBounds?.let { bounds ->
                                        viewModel.savePaint(
                                            canvasWidth = bounds.width.toInt(),
                                            canvasHeight = bounds.height.toInt()
                                        )
                                    }
                                },
                                isSaving = viewModel.isSaving.collectAsState().value,
                                showSuccessAnimation = viewModel.showSuccessAnimation.collectAsState().value
                            )
                        }
                    }

                    // Color Picker FAB
                    ColorPickerFAB(
                        modifier = Modifier.padding(start = 8.dp),
                        currentColor = uiState.brushConfiguration.color,
                        onClick = {
                            toolConfigurationParameter = DrawingConfigurationOption.COLOR
                            showBottomSheet = true
                        }
                    )
                }
            }
            }
        }
    }



    if (showBottomSheet) {
        val uiState = viewModel.uiState.collectAsState().value

        ToolConfiguratorBottomSheet(
            drawingConfigurationOption = toolConfigurationParameter,
            onDismissRequest = { showBottomSheet = false },
            sheetState = bottomSheetState,
            scope = scope,
            onHideBottomSheet = { showBottomSheet = false },
            onColorSelected = {
                viewModel.handleEvent(
                    EditorEvent.UpdateToolColor(it)
                )
            },
            onThicknessSelected = {
                viewModel.handleEvent(
                    EditorEvent.UpdateToolThickness(it)
                )
                sliderPosition = it
            },
            thicknessSliderPosition = sliderPosition,
            // New parameters for color palette system
            colorPalettes = uiState.colorPalettes,
            currentColor = uiState.brushConfiguration.color,
            onToggleColorCategory = { categoryIndex ->
                viewModel.handleEvent(EditorEvent.ToggleColorCategory(categoryIndex))
            }
        )
    }


}

@Composable
private fun SuccessAnimationOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.3f))
            .clickable(enabled = false) { }, // Block interaction
        contentAlignment = Alignment.Center
    ) {
        LottieAnimation(
            composition = rememberLottieComposition(
                LottieCompositionSpec.RawRes(R.raw.save_success)
            ).value,
            iterations = 1,
            modifier = Modifier.size(300.dp)
        )
    }
}

@Composable
private fun ErrorOverlay(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 80.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = message,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Preview
@Composable
fun DrawingDeskPreview() {
    DrawingDesk()
}


