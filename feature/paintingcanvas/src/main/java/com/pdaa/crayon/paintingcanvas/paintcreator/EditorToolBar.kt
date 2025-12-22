package com.pdaa.crayon.paintingcanvas.paintcreator

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.pdaa.crayon.paintingcanvas.data.EditorTool

@Composable
fun EditorToolBar(
    modifier: Modifier = Modifier,
    onToolSelected: (tool: EditorTool) -> Unit,
    closeEditor: () -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { closeEditor() }) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(
                    id = com.pdaa.crayon.ui.common.R.string.close_story_editor_description),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        /*Tool(
            tool = EditorTool.Text,
            onSelected = onToolSelected
        )*/
        Tool(
            tool = EditorTool.Brush(),
            onSelected = onToolSelected
        )
        /*Tool(
            tool = EditorTool.Emoji,
            onSelected = onToolSelected
        )*/
    }
}

@Preview
@Composable
fun EditorToolBarPreview() {
    EditorToolBar(
        modifier = Modifier,
        onToolSelected = {},
        closeEditor = {}
    )
}