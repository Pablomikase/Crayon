package com.pdaa.crayon.paintingcanvas.colorPalete

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun ColorPaletteFloatingActBut(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    IconButton(
        onClick = { onClick() },
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Default.ColorLens,
            contentDescription = stringResource(id = com.pdaa.crayon.ui.common.R.string.show_hide_color_palette),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

}

@Preview
@Composable
fun ColorPaletteFloatingActButPreview() {
    ColorPaletteFloatingActBut(
        modifier = Modifier,
        onClick = {}
    )
}

