package com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun ColorThicknessSlider(
    modifier: Modifier = Modifier,
    onThicknessSelected: (selectedThikness: Float) -> Unit,
    thicknessSliderPosition: Float,
    bottomSpacing: Int = 0,
) {
    Column(modifier = modifier) {
        Slider(
            modifier = Modifier,
            value = thicknessSliderPosition,
            onValueChange = {
                onThicknessSelected(it)
            },
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.secondary,
                activeTrackColor = MaterialTheme.colorScheme.secondary,
                inactiveTickColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
            steps = 6,
            valueRange = 10f..75f,
        )

        if (bottomSpacing > 0) {
            Spacer(modifier = Modifier.height(bottomSpacing.dp))
        }
    }
}

@Preview
@Composable
fun ColorThicknessSliderPreview() {
    ColorThicknessSlider(
        onThicknessSelected = {},
        thicknessSliderPosition = 10f,
    )
}
