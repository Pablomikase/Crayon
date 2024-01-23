package com.pdaa.crayon.canvas.paintCreator

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.pdaa.crayon.R
import com.pdaa.crayon.canvas.data.EditorEvent
import com.pdaa.crayon.canvas.data.EditorState


@Composable
fun PaintCreator(
    modifier: Modifier = Modifier,
    state: EditorState,
    handleEvent: (event: EditorEvent) -> Unit
) {

    BoxWithConstraints(
        modifier = modifier
            .background(Color.Gray)
            .fillMaxSize()
    ) {
        Image(
            modifier = Modifier.fillMaxSize(),
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = null,
            contentScale = ContentScale.Crop
        )
        /*ActionsBar(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            selectedTool = state.selectedTool,
            drawingObjects = state.drawingObjects,
            handleEvent = handleEvent
        )*/

        DrawingArea(
            modifier = modifier,
            selectedTool = state.selectedTool,
            drawingObjects = state.drawingObjects,
            currentPath = state.currentDrawingPath,
            handleEvent = handleEvent
        )


    }

}

@Preview
@Composable
fun PaintCreatorPreview() {
    PaintCreator(
        modifier = Modifier,
        state = EditorState(),
        handleEvent = {}
    )
}

private const val TAG = "PaintCreator"
