package com.pdaa.crayon.paintingcanvas.magnifier

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.pdaa.crayon.common.theme.CrayonShapes
import com.pdaa.crayon.common.utils.CanvasConstants
import com.pdaa.crayon.paintingcanvas.brush.BrushThickness
import com.pdaa.crayon.paintingcanvas.data.EditorObject
import java.io.File

/**
 * Calculates the transformation applied by ContentScale.Fit
 * Returns (scale, offset) where scale is uniform scaling factor and offset centers the content
 */
private fun calculateContentScaleFit(
    containerWidth: Float,
    containerHeight: Float,
    contentWidth: Float,
    contentHeight: Float,
): Pair<Float, Offset> {
    // Safety check for invalid dimensions
    if (contentWidth <= 0f ||
        contentHeight <= 0f ||
        containerWidth <= 0f ||
        containerHeight <= 0f
    ) {
        return Pair(1f, Offset.Zero)
    }

    // ContentScale.Fit scales uniformly to fit inside container
    val scale = minOf(
        containerWidth / contentWidth,
        containerHeight / contentHeight,
    )

    // Calculate scaled dimensions
    val scaledWidth = contentWidth * scale
    val scaledHeight = contentHeight * scale

    // Calculate centering offset
    val offsetX = (containerWidth - scaledWidth) / 2f
    val offsetY = (containerHeight - scaledHeight) / 2f

    return Pair(scale, Offset(offsetX, offsetY))
}

/**
 * A magnifier view that displays a zoomed-in (2x) view of the drawing canvas
 * centered on the current touch position.
 *
 * Features:
 * - Appears when user touches canvas, auto-hides 1.5s after finger lifts
 * - Smooth fade + scale animations following Material 3 Expressive principles
 * - Rectangular shape to maximize visible area
 * - 2x zoom level for detail work
 * - Shows both the drawing template and user strokes
 * - Replicates ContentScale.Fit transformation for accurate SVG positioning
 * - Double border: inner border shows current brush color, outer border shows rainbow gradient
 * - Brush thickness indicator showing current brush size (only when actively drawing)
 *
 * @param modifier Modifier to be applied to the magnifier
 * @param touchPosition Current/last touch position in canvas coordinates
 * @param canvasBounds Bounds of the main canvas for viewport clamping
 * @param drawingObjects List of all completed drawing paths
 * @param currentPath Currently active drawing path
 * @param brushThickness Current brush thickness as a fraction of the canvas width
 * @param brushColor Current brush color for indicator and inner border
 * @param pathVersion Version counter to trigger recomposition when paths change
 * @param drawingSourceId Resource ID of the drawing template SVG (for local drawings)
 * @param drawingSvgPath File path to downloaded SVG (for remote drawings)
 * @param drawingName Name of the drawing for content description
 * @param isActivelyDrawing Whether user is currently touching the screen (for brush indicator)
 */
@Composable
fun MagnifierView(
    modifier: Modifier = Modifier,
    touchPosition: Offset?,
    canvasBounds: Rect,
    drawingObjects: List<EditorObject>,
    currentPath: EditorObject.BrushPath?,
    brushThickness: Float,
    brushColor: Color,
    pathVersion: Long,
    drawingSourceId: Int? = null,
    drawingSvgPath: String? = null,
    drawingName: String,
    isActivelyDrawing: Boolean = false,
) {
    // Constants for magnifier appearance
    val zoomLevel = remember { 2f }
    val context = LocalContext.current

    // State to trigger Canvas recomposition when async image loads
    val invalidationTrigger = remember { mutableLongStateOf(0L) }

    // Load SVG painter based on available source (local resource or downloaded file)
    val svgPainter = when {
        drawingSourceId != null -> painterResource(id = drawingSourceId)
        drawingSvgPath != null -> {
            val painter = rememberAsyncImagePainter(
                model = ImageRequest.Builder(context)
                    .data(File(drawingSvgPath))
                    .decoderFactory(SvgDecoder.Factory())
                    // CRITICAL: SVGs need explicit size for Coil to decode them
                    .size(
                        width = canvasBounds.width.toInt(),
                        height = canvasBounds.height.toInt(),
                    )
                    .build(),
            )

            // Trigger recomposition when painter finishes loading
            LaunchedEffect(painter.state) {
                if (painter.state is AsyncImagePainter.State.Success) {
                    invalidationTrigger.longValue = System.currentTimeMillis()
                }
            }

            painter
        }
        else -> null
    }

    // Default to center of canvas when not touching
    val effectiveTouchPosition = touchPosition ?: Offset(
        canvasBounds.width / 2f,
        canvasBounds.height / 2f,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = CanvasConstants.CANVAS_BACKGROUND_COLOR,
                shape = CrayonShapes.canvasContainer,
            )
            .clip(CrayonShapes.canvasContainer)
            .border(
                width = 4.dp,
                color = brushColor, // Border with current brush color
                shape = CrayonShapes.canvasContainer,
            ),
    ) {
        // Force recomposition key when async image loads or paths change
        androidx.compose.runtime.key(invalidationTrigger.longValue, pathVersion) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Get SVG intrinsic dimensions (if painter is available)
                // Note: AsyncImagePainter may have unspecified size (0x0 or NaN) while loading
                val svgIntrinsicSize = svgPainter?.intrinsicSize
                val svgIntrinsicWidth = svgIntrinsicSize?.width?.takeIf { it.isFinite() && it > 0f } ?: 0f
                val svgIntrinsicHeight = svgIntrinsicSize?.height?.takeIf { it.isFinite() && it > 0f } ?: 0f

                // Calculate ContentScale.Fit transformation (same as main canvas)
                // Only calculate if painter has valid dimensions (> 0)
                val (svgScale, svgOffset) =
                    if (svgPainter != null && svgIntrinsicWidth > 0f && svgIntrinsicHeight > 0f) {
                        calculateContentScaleFit(
                            containerWidth = canvasBounds.width,
                            containerHeight = canvasBounds.height,
                            contentWidth = svgIntrinsicWidth,
                            contentHeight = svgIntrinsicHeight,
                        )
                    } else {
                        Pair(1f, Offset.Zero)
                    }

                // Calculate viewport dimensions (area of original canvas to show)
                val viewportWidth = size.width / zoomLevel
                val viewportHeight = size.height / zoomLevel

                // Center viewport on touch point, clamped to canvas bounds
                val viewportLeft = (effectiveTouchPosition.x - viewportWidth / 2f)
                    .coerceIn(0f, canvasBounds.width - viewportWidth)
                val viewportTop = (effectiveTouchPosition.y - viewportHeight / 2f)
                    .coerceIn(0f, canvasBounds.height - viewportHeight)

                // ========================================
                // LAYER 1: User Strokes (bottom layer)
                // ========================================
                drawContext.canvas.save()

                // Apply viewport transformations
                drawContext.transform.scale(zoomLevel, zoomLevel, pivot = Offset.Zero)
                drawContext.transform.translate(-viewportLeft, -viewportTop)

                // Render all BrushPath strokes
                (drawingObjects + currentPath)
                    .filterIsInstance<EditorObject.BrushPath>()
                    .forEach { drawingObject ->
                        drawPath(
                            path = drawingObject.path,
                            color = drawingObject.brushConfiguration.color,
                            style = Stroke(
                                width = BrushThickness.toPixels(
                                    drawingObject.brushConfiguration.thickness,
                                    canvasBounds.width,
                                ),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }

                // Render MirroredBrushPath strokes — original half then mirrored half.
                // The mirror axis is the canvas-space centre, NOT the magnifier viewport.
                drawingObjects
                    .filterIsInstance<EditorObject.MirroredBrushPath>()
                    .forEach { drawingObject ->
                        val stroke = Stroke(
                            width = BrushThickness.toPixels(
                                drawingObject.brushConfiguration.thickness,
                                canvasBounds.width,
                            ),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        )

                        // Original
                        drawPath(
                            path = drawingObject.path,
                            color = drawingObject.brushConfiguration.color,
                            style = stroke,
                        )

                        // Mirrored across canvas centre
                        drawContext.canvas.save()
                        drawContext.transform.scale(
                            scaleX = -1f,
                            scaleY = 1f,
                            pivot = Offset(canvasBounds.width / 2f, 0f),
                        )
                        drawPath(
                            path = drawingObject.path,
                            color = drawingObject.brushConfiguration.color,
                            style = stroke,
                        )
                        drawContext.canvas.restore()
                    }

                drawContext.canvas.restore()

                // ========================================
                // LAYER 2: SVG Template (middle layer)
                // ========================================
                if (svgPainter != null && svgIntrinsicWidth > 0f && svgIntrinsicHeight > 0f) {
                    drawContext.canvas.save()

                    // Apply viewport transformations (identical to Layer 1)
                    drawContext.transform.scale(zoomLevel, zoomLevel, pivot = Offset.Zero)
                    drawContext.transform.translate(-viewportLeft, -viewportTop)

                    // Apply ContentScale.Fit transformation in canvas coordinate space
                    drawContext.transform.translate(svgOffset.x, svgOffset.y)
                    drawContext.transform.scale(svgScale, svgScale, pivot = Offset.Zero)

                    // Draw SVG at its intrinsic size
                    with(svgPainter) {
                        draw(
                            size = androidx.compose.ui.geometry.Size(
                                svgIntrinsicWidth,
                                svgIntrinsicHeight,
                            ),
                        )
                    }

                    drawContext.canvas.restore()
                }

                // ========================================
                // LAYER 3: Brush Indicator (top layer)
                // ========================================
                if (isActivelyDrawing) {
                    drawContext.canvas.save()

                    // Apply viewport transformations (identical to other layers)
                    drawContext.transform.scale(zoomLevel, zoomLevel, pivot = Offset.Zero)
                    drawContext.transform.translate(-viewportLeft, -viewportTop)

                    // Draw brush indicator at touch position in canvas coordinate space
                    drawCircle(
                        color = brushColor.copy(alpha = 0.3f),
                        radius = BrushThickness.toPixels(brushThickness, canvasBounds.width) / 2f,
                        center = effectiveTouchPosition,
                        style = Stroke(width = 2f),
                    )

                    drawContext.canvas.restore()
                }
            }
        }
    }
}
