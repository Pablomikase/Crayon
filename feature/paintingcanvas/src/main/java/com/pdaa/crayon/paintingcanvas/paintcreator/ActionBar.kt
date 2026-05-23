package com.pdaa.crayon.paintingcanvas.paintcreator

import android.util.Log
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.data.EditorObject
import com.pdaa.crayon.paintingcanvas.data.EditorTool

@Composable
fun ActionsBar(
    modifier: Modifier = Modifier,
    selectedTool: EditorTool?,
    drawingObjects: List<EditorObject>?,
    handleEvent: (event: EditorEvent) -> Unit,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.4f),
    ) {
        if (selectedTool == null) {
            EditorToolBar(
                modifier = Modifier.fillMaxWidth(),
                onToolSelected = {
                    handleEvent(EditorEvent.ToolSelected(it))
                },
                closeEditor = {
                    handleEvent(EditorEvent.CloseEditor)
                },
            )
        } else if (selectedTool is EditorTool.Brush) {
            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (!drawingObjects.isNullOrEmpty()) {
                    IconButton(onClick = {
                        Log.i(TAG, "undo button pressed")
                        handleEvent(EditorEvent.Undo)
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription =
                            stringResource(
                                id = com.pdaa.crayon.ui.common.R.string.undo_description_button,
                            ),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {
                    handleEvent(EditorEvent.UnselectTool)
                }) {
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = stringResource(
                            id = com.pdaa.crayon.ui.common.R.string.done_button_description,
                        ),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun ActionBarPreview() {
    ActionsBar(selectedTool = null, drawingObjects = null, handleEvent = {})
}

private const val TAG = "ActionBar"
