package com.pdaa.crayon.paintingcanvas.paintcreator

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.pdaa.crayon.paintingcanvas.data.EditorTool

@Composable
fun Tool(
    modifier: Modifier = Modifier,
    tool: EditorTool,
    onSelected: (tool: EditorTool) -> Unit
) {
    IconButton(onClick = { onSelected(tool) }) {
        Icon(
            modifier = modifier,
            imageVector = tool.icon,
            contentDescription = stringResource(
                id = tool.description),
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview
@Composable
fun ToolPreview() {
    Tool(
        modifier = Modifier,
        tool = EditorTool.Brush(),
        onSelected = {}
    )
}