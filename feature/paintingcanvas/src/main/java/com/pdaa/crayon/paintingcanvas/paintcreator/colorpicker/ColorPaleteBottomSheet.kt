package com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.utils.ColorPaletteCategory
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
    thicknessSliderPosition: Float,
    // New parameters for color palette system
    colorPalettes: List<ColorPaletteCategory>,
    currentColor: Color,
    onToggleColorCategory: (Int) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = { onDismissRequest() },
        sheetState = sheetState
    ) {

        Column {
            when (drawingConfigurationOption) {
                DrawingConfigurationOption.COLOR -> ColorPicker(
                    modifier = Modifier.padding(bottom = 50.dp),
                    colorPalettes = colorPalettes,
                    currentColor = currentColor,
                    onColorSelected = {
                        onColorSelected(it)
                        closeBottomSheet(
                            scope = scope,
                            sheetState = sheetState,
                            onHideBottomSheet = onHideBottomSheet
                        )
                    },
                    onToggleCategory = onToggleColorCategory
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
