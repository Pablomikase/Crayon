package com.pdaa.crayon.paintingcanvas.paintcreator

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import com.pdaa.crayon.common.utils.CanvasConstants
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.pdaa.crayon.paintingcanvas.EditorViewModel
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.data.EditorState
import org.koin.androidx.compose.koinViewModel


@Composable
fun PaintCreator(
    modifier: Modifier = Modifier,
    state: EditorState,
    handleEvent: (event: EditorEvent) -> Unit,
    onDrawingStart: (androidx.compose.ui.geometry.Offset) -> Unit = {},
    onDrawingMove: (androidx.compose.ui.geometry.Offset) -> Unit = {},
    onDrawingEnd: () -> Unit = {}
) {
    val editorViewModel: EditorViewModel = koinViewModel()

    Box(
        modifier = modifier
            .background(CanvasConstants.CANVAS_BACKGROUND_COLOR)
            .fillMaxSize()
    ) {
        DrawingArea(
            modifier = Modifier.fillMaxSize(),
            selectedTool = state.selectedTool,
            drawingObjects = state.drawingObjects,
            currentPath = state.currentDrawingPath,
            pathVersion = state.pathVersion,
            handleEvent = handleEvent,
            onDrawingStart = onDrawingStart,
            onDrawingMove = onDrawingMove,
            onDrawingEnd = onDrawingEnd
        )
        // Only show template image if sourceId is available (local drawings)
        editorViewModel.drawing.sourceId?.let { sourceId ->
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(id = sourceId),
                contentDescription = editorViewModel.drawing.name,
                contentScale = ContentScale.Fit
            )
        }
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
