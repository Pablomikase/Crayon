package com.pdaa.crayon.paintingcanvas.paintcreator

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.pdaa.crayon.common.utils.CanvasConstants
import com.pdaa.crayon.entity.BlankDrawing
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.paintingcanvas.MirrorAxisIndicator
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.data.EditorState
import java.io.File

@Composable
fun PaintCreator(
    modifier: Modifier = Modifier,
    drawing: Drawing,
    state: EditorState,
    handleEvent: (event: EditorEvent) -> Unit,
    onDrawingStart: (androidx.compose.ui.geometry.Offset) -> Unit = {},
    onDrawingMove: (androidx.compose.ui.geometry.Offset) -> Unit = {},
    onDrawingEnd: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .background(CanvasConstants.CANVAS_BACKGROUND_COLOR)
            .fillMaxSize(),
    ) {
        DrawingArea(
            modifier = Modifier.fillMaxSize(),
            selectedTool = state.selectedTool,
            drawingObjects = state.drawingObjects,
            currentPath = state.currentDrawingPath,
            pathVersion = state.pathVersion,
            isMirrorMode = state.isMirrorMode,
            isEraserMode = state.isEraserMode,
            handleEvent = handleEvent,
            onDrawingStart = onDrawingStart,
            onDrawingMove = onDrawingMove,
            onDrawingEnd = onDrawingEnd,
        )

        // Template image overlay (supports both local R.drawable and remote SVG files).
        // Read from the `drawing` param — not from the ViewModel — so the right
        // template renders on every navigation, regardless of any VM reuse.
        val sourceId = drawing.sourceId
        val svgPath = drawing.svgPath

        when {
            // Local drawing with R.drawable resource
            sourceId != null -> {
                Image(
                    modifier = Modifier.fillMaxSize(),
                    painter = painterResource(id = sourceId),
                    contentDescription = drawing.name,
                    contentScale = ContentScale.Fit,
                )
            }

            // Remote drawing with downloaded SVG file
            svgPath != null -> {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(File(svgPath))
                        .decoderFactory(SvgDecoder.Factory())
                        .crossfade(true)
                        .build(),
                    contentDescription = drawing.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            }

            // No template available (shouldn't happen, but handle gracefully)
            else -> {
                // Draw nothing - user paints on blank canvas
            }
        }

        // Mirror axis indicator — sits on top of the template image so it
        // remains visible regardless of whether a template is loaded.
        MirrorAxisIndicator(visible = state.isMirrorMode)
    }
}

@Preview
@Composable
fun PaintCreatorPreview() {
    PaintCreator(
        modifier = Modifier,
        drawing = BlankDrawing.create(),
        state = EditorState(),
        handleEvent = {},
    )
}
