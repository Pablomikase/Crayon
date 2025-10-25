package com.pdaa.crayon.paintingcanvas.paintcreator.colorpicker

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.pdaa.crayon.paintingcanvas.R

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
            imageVector = Icons.AutoMirrored.Filled.Undo,
            contentDescription = stringResource(id = R.string.undo_description_button),
            tint = Color.Gray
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
            imageVector = Icons.Default.Edit,
            contentDescription = stringResource(id = R.string.select_thickness_description_button),
            tint = Color.Gray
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
            contentDescription = stringResource(id = R.string.save),
            tint = Color.Gray
        )
    }
}