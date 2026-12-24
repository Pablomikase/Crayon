package com.pdaa.crayon.paintingcanvas.paintcreator

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInteropFilter
import com.pdaa.crayon.paintingcanvas.brush.BrushThickness
import com.pdaa.crayon.paintingcanvas.data.BrushConfiguration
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
    isMirrorMode: Boolean,
    isEraserMode: Boolean,
    handleEvent: (event: EditorEvent) -> Unit,
    onDrawingStart: (androidx.compose.ui.geometry.Offset) -> Unit = {},
    onDrawingMove: (androidx.compose.ui.geometry.Offset) -> Unit = {},
    onDrawingEnd: () -> Unit = {},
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
                        event,
                    ),
                )
                true
            },
    ) {
        // Force read of pathVersion to trigger recomposition
        @Suppress("UNUSED_EXPRESSION")
        pathVersion

        // 1. Render finalized BrushPath objects
        drawingObjects
            .filterIsInstance<EditorObject.BrushPath>()
            .forEach { obj ->
                drawBrushPath(obj.path, obj.brushConfiguration)
            }

        // 2. Render finalized MirroredBrushPath objects (twice each)
        drawingObjects
            .filterIsInstance<EditorObject.MirroredBrushPath>()
            .forEach { obj ->
                drawBrushPath(obj.path, obj.brushConfiguration)
                drawMirrored {
                    drawBrushPath(obj.path, obj.brushConfiguration)
                }
            }

        // 3. Render the in-progress current stroke (live preview)
        (currentPath as? EditorObject.BrushPath)?.let { live ->
            drawBrushPath(live.path, live.brushConfiguration)
            // Mirror the live preview only when mirror mode is active and we
            // are not erasing — keeps undo/erase semantics simple.
            if (isMirrorMode && !isEraserMode) {
                drawMirrored {
                    drawBrushPath(live.path, live.brushConfiguration)
                }
            }
        }
    }
}

private fun DrawScope.drawBrushPath(path: Path, config: BrushConfiguration) {
    drawPath(
        path = path,
        color = config.color,
        style = Stroke(
            width = BrushThickness.toPixels(config.thickness, size.width),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}

private inline fun DrawScope.drawMirrored(block: DrawScope.() -> Unit) {
    scale(scaleX = -1f, scaleY = 1f, pivot = Offset(size.width / 2f, 0f)) {
        block()
    }
}
