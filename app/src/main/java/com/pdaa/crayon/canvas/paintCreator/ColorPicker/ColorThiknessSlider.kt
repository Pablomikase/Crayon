package com.pdaa.crayon.canvas.paintCreator.ColorPicker

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun ColorThicknessSlider(
    modifier: Modifier = Modifier,
    onThicknessSelected: (selectedThikness: Float) -> Unit,
    thicknessSliderPosition: Float
) {

    Slider(
        modifier = modifier,
        value = thicknessSliderPosition,
        onValueChange = {
            onThicknessSelected(it)
        },
        colors = SliderDefaults.colors(
            thumbColor = MaterialTheme.colorScheme.secondary,
            activeTrackColor = MaterialTheme.colorScheme.secondary,
            inactiveTickColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        steps = 6,
        valueRange = 10f..75f
    )

}

@Preview
@Composable
fun ColorThicknessSliderPreview() {
    ColorThicknessSlider(
        onThicknessSelected = {},
        thicknessSliderPosition = 10f
    )
}