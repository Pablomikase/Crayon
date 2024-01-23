package com.pdaa.crayon.canvas.paintCreator

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.canvas.data.EditorTool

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
            tint = Color.White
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