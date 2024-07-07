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
import com.pdaa.crayon.canvas.EditorViewModel
import com.pdaa.crayon.canvas.data.EditorEvent
import com.pdaa.crayon.canvas.data.EditorState
import org.koin.androidx.compose.getViewModel


@Composable
fun PaintCreator(
    modifier: Modifier = Modifier,
    state: EditorState,
    handleEvent: (event: EditorEvent) -> Unit
) {
    val editorViewModel: EditorViewModel = getViewModel()

    BoxWithConstraints(
        modifier = modifier
            .background(Color.White)
            .fillMaxSize()
    ) {
        DrawingArea(
            modifier = modifier,
            selectedTool = state.selectedTool,
            drawingObjects = state.drawingObjects,
            currentPath = state.currentDrawingPath,
            handleEvent = handleEvent
        )
        Image(
            modifier = Modifier.fillMaxSize(),
            painter = painterResource(id = editorViewModel.drawing.sourceId),
            contentDescription = editorViewModel.drawing.name,
            contentScale = ContentScale.Crop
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
