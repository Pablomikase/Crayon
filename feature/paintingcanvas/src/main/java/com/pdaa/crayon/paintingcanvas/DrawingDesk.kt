package com.pdaa.crayon.paintingcanvas


import android.os.Build
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.utils.AspectRatioConstants
import com.pdaa.crayon.paintingcanvas.colorPalete.ColorPaletteFloatingActBut
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.paintcreator.PaintCreator
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.DrawingConfigurationOption
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.SavePaintButton
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.SelectThicknessButton
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.ToolConfiguratorBottomSheet
import com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker.UndoButton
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
    var sliderPosition by remember { mutableFloatStateOf(10f) }


    Box(
        modifier = modifier
            .fillMaxSize()
    ) {

        var composableBounds by remember { mutableStateOf<Rect?>(null) }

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
            handleEvent = viewModel::handleEvent
        )

        val scrollState = ScrollableState { 0f }

        if (viewModel.bottomBarState.collectAsState().value) Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .scrollable(
                    state = scrollState,
                    orientation = Orientation.Horizontal
                ),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            UndoButton(
                onClick = { viewModel.handleEvent(EditorEvent.Undo) })

            SelectThicknessButton {
                toolConfigurationParameter = DrawingConfigurationOption.THICKNESS
                showBottomSheet = true
            }

            ColorPaletteFloatingActBut(
                modifier = Modifier,
                onClick = {
                    toolConfigurationParameter = DrawingConfigurationOption.COLOR
                    showBottomSheet = true
                }
            )

            SavePaintButton(
                modifier = Modifier,
                onClick = {
                    composableBounds?.let { bounds ->
                        viewModel.savePaint(
                            canvasWidth = bounds.width.toInt(),
                            canvasHeight = bounds.height.toInt()
                        )
                    }
                }
            )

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

@Preview
@Composable
fun DrawingDeskPreview() {
    DrawingDesk()
}


