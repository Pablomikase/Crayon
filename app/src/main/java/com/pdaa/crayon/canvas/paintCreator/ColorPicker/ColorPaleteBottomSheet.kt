package com.pdaa.crayon.canvas.paintCreator.ColorPicker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

enum class DrawingConfigurationOption {
    COLOR, THICKNESS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolConfiguratorBottomSheet(
    drawingConfigurationOption: DrawingConfigurationOption = DrawingConfigurationOption.COLOR,
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    scope: CoroutineScope,
    onHideBottomSheet: () -> Unit,
    onColorSelected: (color: Color) -> Unit,
    onThicknessSelected: (thicknessSelected: Float) -> Unit,
    thicknessSliderPosition: Float
) {
    ModalBottomSheet(
        onDismissRequest = { onDismissRequest() },
        sheetState = sheetState
    ) {

        Column {
            when (drawingConfigurationOption) {
                DrawingConfigurationOption.COLOR -> ColorPicker(
                    modifier = Modifier.padding(bottom = 50.dp),
                    onColorSelected = {
                        onColorSelected(it)
                        closeBottomSheet(
                            scope = scope,
                            sheetState = sheetState,
                            onHideBottomSheet = onHideBottomSheet
                        )
                    }
                )

                DrawingConfigurationOption.THICKNESS -> ColorThicknessSlider(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 50.dp),
                    onThicknessSelected = { onThicknessSelected(it) },
                    thicknessSliderPosition = thicknessSliderPosition
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private fun closeBottomSheet(
    scope: CoroutineScope,
    sheetState: SheetState,
    onHideBottomSheet: () -> Unit,
) {
    scope.launch { sheetState.hide() }.invokeOnCompletion {
        if (!sheetState.isVisible) {
            onHideBottomSheet()
        }
    }
}
