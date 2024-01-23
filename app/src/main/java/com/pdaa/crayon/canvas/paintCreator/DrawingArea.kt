package com.pdaa.crayon.canvas.paintCreator

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInteropFilter
import com.pdaa.crayon.canvas.data.BrushConfiguration
import com.pdaa.crayon.canvas.data.EditorEvent
import com.pdaa.crayon.canvas.data.EditorObject
import com.pdaa.crayon.canvas.data.EditorTool
import kotlin.random.Random


@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DrawingArea(
    modifier: Modifier = Modifier,
    selectedTool: EditorTool?,
    drawingObjects: List<EditorObject>,
    currentPath: EditorObject?,
    handleEvent: (event: EditorEvent) -> Unit
) {
    Canvas(
        modifier = modifier
            .pointerInteropFilter { event ->
                handleEvent(
                    EditorEvent.BrushEvent(
                        event
                    )
                )
                true
            }
    ) {
        (drawingObjects + currentPath)
            .filterIsInstance<EditorObject.BrushPath>()
            .forEach { drawingObject ->
                drawPath(
                    path = drawingObject.path.value,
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

private val testingPaths = List<EditorObject>(4) {
    EditorObject.BrushPath(
        path = mutableStateOf(Path().apply {
            lineTo(100f * Random.nextInt(4), 100f * Random.nextInt(4))
        }),
        brushConfiguration = BrushConfiguration()
    )
}