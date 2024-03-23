package com.pdaa.crayon.canvas


import android.app.Activity
import android.os.Build
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.R
import com.pdaa.crayon.canvas.colorPalete.ColorPaletteFloatingActBut
import com.pdaa.crayon.canvas.data.EditorEvent
import com.pdaa.crayon.canvas.paintCreator.ColorPicker.DrawingConfigurationOption
import com.pdaa.crayon.canvas.paintCreator.ColorPicker.SavePaintButton
import com.pdaa.crayon.canvas.paintCreator.ColorPicker.SelectThicknessButton
import com.pdaa.crayon.canvas.paintCreator.ColorPicker.ToolConfiguratorBottomSheet
import com.pdaa.crayon.canvas.paintCreator.ColorPicker.UndoButton
import com.pdaa.crayon.canvas.paintCreator.PaintCreator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.androidx.compose.getViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawingDesk() {

    val viewModel: EditorViewModel = getViewModel()
    val bottomSheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }
    var toolConfigurationParameter by remember { mutableStateOf(DrawingConfigurationOption.COLOR) }
    var sliderPosition by remember { mutableFloatStateOf(10f) }
    val activity = (LocalContext.current as? Activity)

    Scaffold(

    ) { paddingValues ->

        Box {

            val view: View = LocalView.current
            var composableBounds by remember { mutableStateOf<Rect?>(null) }

            PaintCreator(
                modifier = Modifier

                    .fillMaxSize()
                    .padding(paddingValues)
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
                        viewModel.bottomBarState.update { false }
                        viewModel.viewModelScope.launch {
                            delay(500)
                            viewModel.savePaint(view.screenshot(composableBounds!!))
                            viewModel.bottomBarState.update { true }
                        }
                    }
                )

            }

        }

        OutlinedButton(
            modifier = Modifier.padding(16.dp),
        shape = CircleShape,
            onClick = { activity?.finish() }) {
            Icon(imageVector = Icons.Default.ArrowBackIosNew, contentDescription = stringResource(
                id = R.string.go_back_button_description
            ))
        }

        if (showBottomSheet) {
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
                thicknessSliderPosition = sliderPosition
            )
        }
    }


}

private const val TAG = "DrawingDesk"

