package com.pdaa.crayon.canvas.paintCreator.ColorPicker

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.rounded.CallMissed
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.pdaa.crayon.R

@Composable
fun UndoButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    IconButton(
        modifier = modifier,
        onClick = { onClick() }
    ) {
        Icon(
            imageVector = Icons.Rounded.CallMissed,
            contentDescription = stringResource(id = R.string.undo_description_button)
        )
    }
}

@Composable
fun SelectThicknessButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    IconButton(
        modifier = modifier,
        onClick = { onClick() }) {
        Icon(
            imageVector = Icons.Default.Brush,
            contentDescription = stringResource(id = R.string.select_thickness_description_button)
        )
    }
}

@Composable
fun SavePaintButton(
    modifier: Modifier,
    onClick: () -> Unit
) {
    IconButton(
        modifier = modifier,
        onClick = { onClick() }) {
        Icon(
            imageVector = Icons.Default.Save,
            contentDescription = stringResource(id = com.google.android.material.R.string.mtrl_picker_save)
        )
    }
}