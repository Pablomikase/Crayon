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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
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
import androidx.window.core.layout.WindowSizeClass
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonShapes
import com.pdaa.crayon.common.utils.AspectRatioConstants
import com.pdaa.crayon.entity.BlankDrawing
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.magnifier.MagnifierView
import com.pdaa.crayon.paintingcanvas.paintcreator.PaintCreator
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.DrawingConfigurationOption
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.ToolConfiguratorBottomSheet
import com.pdaa.crayon.paintingcanvas.paintcreator.toolbar.ExpressiveBottomToolbar
import com.pdaa.crayon.paintingcanvas.paintcreator.toolbar.ExpressiveSideToolbar
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawingDesk(modifier: Modifier = Modifier, drawing: Drawing, onCanvasBoundsChanged: (Rect) -> Unit = {}) {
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

    var composableBounds by remember { mutableStateOf<Rect?>(null) }
    val uiState = viewModel.uiState.collectAsState().value

    // Magnifier animations
    val magnifierAlpha by animateFloatAsState(
        targetValue = if (showMagnifier) 1f else 0f,
        animationSpec = tween(durationMillis = if (showMagnifier) 300 else 200),
        label = "magnifierAlpha",
    )
    val magnifierScale by animateFloatAsState(
        targetValue = if (showMagnifier) 1f else 0.8f,
        animationSpec = if (showMagnifier) {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            )
        } else {
            tween(durationMillis = 200)
        },
        label = "magnifierScale",
    )

    // Auto-hide magnifier after AUTO_DISMISS_SHORT_MS when drawing stops
    LaunchedEffect(isActivelyDrawing) {
        if (!isActivelyDrawing && showMagnifier) {
            delay(CrayonAnimations.AUTO_DISMISS_SHORT_MS)
            showMagnifier = false
        }
    }

    val isWide = currentWindowAdaptiveInfo()
        .windowSizeClass
        .isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

    val canvasContent: @Composable () -> Unit = {
        PaintCreator(
            modifier = (
                if (isWide) {
                    Modifier
                        .fillMaxHeight(0.9f)
                        .aspectRatio(AspectRatioConstants.PORTRAIT_4_5)
                } else {
                    Modifier
                        .fillMaxWidth(0.85f)
                        .aspectRatio(AspectRatioConstants.PORTRAIT_4_5)
                }
                )
                .clip(CrayonShapes.canvasContainer)
                .border(
                    width = 4.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = CrayonShapes.canvasContainer,
                )
                .onGloballyPositioned {
                    val bounds = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        it.boundsInWindow()
                    } else {
                        it.boundsInRoot()
                    }
                    composableBounds = bounds
                    onCanvasBoundsChanged(bounds)
                },
            drawing = drawing,
            state = uiState,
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
            },
        )

        if (viewModel.showSuccessAnimation.collectAsState().value) {
            SuccessAnimationOverlay()
        }
        viewModel.saveError.collectAsState().value?.let { errorMessage ->
            ErrorOverlay(message = errorMessage)
        }
    }

    val magnifierContent: @Composable (Modifier) -> Unit = { magnifierModifier ->
        composableBounds?.let { bounds ->
            MagnifierView(
                modifier = magnifierModifier.graphicsLayer {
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
                drawingSourceId = drawing.sourceId,
                drawingSvgPath = drawing.svgPath,
                drawingName = drawing.name,
                isActivelyDrawing = isActivelyDrawing,
            )
        }
    }

    if (isWide) {
        Row(modifier = modifier.fillMaxSize()) {
            // Canvas + magnifier as floating overlay
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                canvasContent()
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(width = 200.dp, height = 140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    magnifierContent(Modifier.fillMaxSize())
                }
            }
            ExpressiveSideToolbar(
                modifier = Modifier
                    .width(220.dp)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                thickness = uiState.brushConfiguration.thickness,
                brushColor = uiState.brushConfiguration.color,
                onThicknessChange = { newThickness ->
                    viewModel.handleEvent(EditorEvent.UpdateToolThickness(newThickness))
                },
                onThicknessChangeEnd = { finalThickness ->
                    viewModel.handleEvent(EditorEvent.LogThicknessChange(finalThickness))
                },
                onUndoClick = { viewModel.handleEvent(EditorEvent.Undo) },
                onRedoClick = { viewModel.handleEvent(EditorEvent.Redo) },
                undoEnabled = uiState.drawingObjects.isNotEmpty(),
                redoEnabled = uiState.redoStack.isNotEmpty(),
                onEraserClick = { viewModel.handleEvent(EditorEvent.ToggleEraser(!uiState.isEraserMode)) },
                isEraserActive = uiState.isEraserMode,
                onColorClick = {
                    toolConfigurationParameter = DrawingConfigurationOption.COLOR
                    showBottomSheet = true
                },
            )
        }
    } else {
        Column(modifier = modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.2f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                magnifierContent(Modifier.fillMaxSize())
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.6f),
                contentAlignment = Alignment.Center,
            ) {
                canvasContent()
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.2f)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()),
                contentAlignment = Alignment.Center,
            ) {
                ExpressiveBottomToolbar(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = uiState.brushConfiguration.thickness,
                    brushColor = uiState.brushConfiguration.color,
                    onThicknessChange = { newThickness ->
                        viewModel.handleEvent(EditorEvent.UpdateToolThickness(newThickness))
                    },
                    onThicknessChangeEnd = { finalThickness ->
                        viewModel.handleEvent(EditorEvent.LogThicknessChange(finalThickness))
                    },
                    onUndoClick = { viewModel.handleEvent(EditorEvent.Undo) },
                    onRedoClick = { viewModel.handleEvent(EditorEvent.Redo) },
                    undoEnabled = uiState.drawingObjects.isNotEmpty(),
                    redoEnabled = uiState.redoStack.isNotEmpty(),
                    onEraserClick = { viewModel.handleEvent(EditorEvent.ToggleEraser(!uiState.isEraserMode)) },
                    isEraserActive = uiState.isEraserMode,
                    onColorClick = {
                        toolConfigurationParameter = DrawingConfigurationOption.COLOR
                        showBottomSheet = true
                    },
                )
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
                    EditorEvent.UpdateToolColor(it),
                )
            },
            onThicknessSelected = {
                viewModel.handleEvent(
                    EditorEvent.UpdateToolThickness(it),
                )
                sliderPosition = it
            },
            thicknessSliderPosition = sliderPosition,
            // New parameters for color palette system
            colorPalettes = uiState.colorPalettes,
            currentColor = uiState.brushConfiguration.color,
            onToggleColorCategory = { categoryIndex ->
                viewModel.handleEvent(EditorEvent.ToggleColorCategory(categoryIndex))
            },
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
        contentAlignment = Alignment.Center,
    ) {
        LottieAnimation(
            composition = rememberLottieComposition(
                LottieCompositionSpec.RawRes(R.raw.save_success),
            ).value,
            iterations = 1,
            modifier = Modifier.size(300.dp),
        )
    }
}

@Composable
private fun ErrorOverlay(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 80.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = message,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
    }
}

@Preview
@Composable
fun DrawingDeskPreview() {
    DrawingDesk(drawing = BlankDrawing.create())
}
