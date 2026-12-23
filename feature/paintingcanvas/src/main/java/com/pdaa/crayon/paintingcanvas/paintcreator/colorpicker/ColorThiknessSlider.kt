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
import com.pdaa.crayon.paintingcanvas.brush.BrushThickness

/**
 * Material slider for brush thickness. Works in slider position (0..1) and maps it
 * to a canvas-width fraction through [BrushThickness].
 *
 * @param thickness Current thickness as a fraction of the canvas width
 */
@Composable
fun ColorThicknessSlider(
    modifier: Modifier = Modifier,
    onThicknessSelected: (selectedThickness: Float) -> Unit,
    thickness: Float,
    bottomSpacing: Int = 0,
) {
    Column(modifier = modifier) {
        Slider(
            modifier = Modifier,
            value = BrushThickness.toSliderPosition(thickness),
            onValueChange = { position ->
                onThicknessSelected(BrushThickness.fromSliderPosition(position))
            },
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.secondary,
                activeTrackColor = MaterialTheme.colorScheme.secondary,
                inactiveTickColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
            steps = 6,
            valueRange = 0f..1f,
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
        thickness = BrushThickness.DEFAULT,
    )
}
