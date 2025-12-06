package com.pdaa.crayon.paintingcanvas.paintcreator

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInteropFilter
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.data.EditorObject
import com.pdaa.crayon.paintingcanvas.data.EditorTool


@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DrawingArea(
    modifier: Modifier = Modifier,
    selectedTool: EditorTool?,
    drawingObjects: List<EditorObject>,
    currentPath: EditorObject?,
    pathVersion: Long,
    handleEvent: (event: EditorEvent) -> Unit,
    onDrawingStart: (androidx.compose.ui.geometry.Offset) -> Unit = {},
    onDrawingMove: (androidx.compose.ui.geometry.Offset) -> Unit = {},
    onDrawingEnd: () -> Unit = {}
) {
    Canvas(
        modifier = modifier
            .pointerInteropFilter { event ->
                // Update magnifier position based on touch events
                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        onDrawingStart(androidx.compose.ui.geometry.Offset(event.x, event.y))
                    }
                    android.view.MotionEvent.ACTION_MOVE -> {
                        onDrawingMove(androidx.compose.ui.geometry.Offset(event.x, event.y))
                    }
                    android.view.MotionEvent.ACTION_UP -> {
                        onDrawingEnd()
                    }
                }

                // Send event to ViewModel (existing logic - unchanged)
                handleEvent(
                    EditorEvent.BrushEvent(
                        event
                    )
                )
                true
            }
    ) {
        // Force read of pathVersion to trigger recomposition
        @Suppress("UNUSED_EXPRESSION")
        pathVersion

        (drawingObjects + currentPath)
            .filterIsInstance<EditorObject.BrushPath>()
            .forEach { drawingObject ->
                drawPath(
                    path = drawingObject.path,
                    color = drawingObject
                        .brushConfiguration.color,
                    style = Stroke(
                        drawingObject
                            .brushConfiguration.thickness,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

    }
}