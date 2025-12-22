package com.pdaa.crayon.paintingcanvas.magnifier

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.utils.CanvasConstants
import com.pdaa.crayon.paintingcanvas.data.EditorObject

/**
 * Calculates the transformation applied by ContentScale.Fit
 * Returns (scale, offset) where scale is uniform scaling factor and offset centers the content
 */
private fun calculateContentScaleFit(
    containerWidth: Float,
    containerHeight: Float,
    contentWidth: Float,
    contentHeight: Float
): Pair<Float, Offset> {
    // Safety check for invalid dimensions
    if (contentWidth <= 0f || contentHeight <= 0f ||
        containerWidth <= 0f || containerHeight <= 0f) {
        return Pair(1f, Offset.Zero)
    }

    // ContentScale.Fit scales uniformly to fit inside container
    val scale = minOf(
        containerWidth / contentWidth,
        containerHeight / contentHeight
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
 * - Glass shadow effect for depth
 * - Brush thickness indicator showing current brush size (only when actively drawing)
 *
 * @param modifier Modifier to be applied to the magnifier
 * @param touchPosition Current/last touch position in canvas coordinates
 * @param canvasBounds Bounds of the main canvas for viewport clamping
 * @param drawingObjects List of all completed drawing paths
 * @param currentPath Currently active drawing path
 * @param brushThickness Current brush thickness for indicator circle
 * @param brushColor Current brush color for indicator and inner border
 * @param pathVersion Version counter to trigger recomposition when paths change
 * @param drawingSourceId Resource ID of the drawing template SVG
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
    drawingSourceId: Int,
    drawingName: String,
    isActivelyDrawing: Boolean = false
) {

    // Constants for magnifier appearance
    val zoomLevel = remember { 2f }
    val cornerRadius = remember { 16.dp }
    val svgPainter = painterResource(id = drawingSourceId)

    // Default to center of canvas when not touching
    val effectiveTouchPosition = touchPosition ?: Offset(
        canvasBounds.width / 2f,
        canvasBounds.height / 2f
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = CanvasConstants.CANVAS_BACKGROUND_COLOR,
                shape = RoundedCornerShape(cornerRadius)
            )
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(cornerRadius),
                spotColor = Color.Black.copy(alpha = 0.3f),
                ambientColor = Color.Black.copy(alpha = 0.15f)
            )
            .clip(RoundedCornerShape(cornerRadius))
            .border(
                width = 4.dp,
                color = brushColor,  // Border with current brush color
                shape = RoundedCornerShape(cornerRadius)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Force read of pathVersion to trigger recomposition when paths change
            @Suppress("UNUSED_EXPRESSION")
            pathVersion

            // Get SVG intrinsic dimensions
            val svgIntrinsicWidth = svgPainter.intrinsicSize.width
            val svgIntrinsicHeight = svgPainter.intrinsicSize.height

            // Calculate ContentScale.Fit transformation (same as main canvas)
            val (svgScale, svgOffset) = calculateContentScaleFit(
                containerWidth = canvasBounds.width,
                containerHeight = canvasBounds.height,
                contentWidth = svgIntrinsicWidth,
                contentHeight = svgIntrinsicHeight
            )

            // Calculate viewport dimensions (area of original canvas to show)
            val viewportWidth = size.width / zoomLevel
            val viewportHeight = size.height / zoomLevel

            // Center viewport on touch point, clamped to canvas bounds
            val viewportLeft = (effectiveTouchPosition.x - viewportWidth / 2f)
                .coerceIn(0f, canvasBounds.width - viewportWidth)
            val viewportTop = (effectiveTouchPosition.y - viewportHeight / 2f)
                .coerceIn(0f, canvasBounds.height - viewportHeight)

            // Save canvas state before transformations
            drawContext.canvas.save()

            // Apply magnifier viewport transformations
            drawContext.transform.scale(zoomLevel, zoomLevel, pivot = Offset.Zero)
            drawContext.transform.translate(-viewportLeft, -viewportTop)

            // Render all drawing paths first (bottom layer, in canvas coordinate space)
            (drawingObjects + currentPath)
                .filterIsInstance<EditorObject.BrushPath>()
                .forEach { drawingObject ->
                    drawPath(
                        path = drawingObject.path,
                        color = drawingObject.brushConfiguration.color,
                        style = Stroke(
                            width = drawingObject.brushConfiguration.thickness,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

            // Apply ContentScale.Fit transformation for SVG (top layer)
            drawContext.transform.translate(svgOffset.x, svgOffset.y)
            drawContext.transform.scale(svgScale, svgScale, pivot = Offset.Zero)

            // Draw SVG at its intrinsic size
            with(svgPainter) {
                draw(
                    size = androidx.compose.ui.geometry.Size(
                        svgIntrinsicWidth,
                        svgIntrinsicHeight
                    )
                )
            }

            // Reset SVG transformations before drawing brush indicator
            drawContext.transform.scale(1f / svgScale, 1f / svgScale, pivot = Offset.Zero)
            drawContext.transform.translate(-svgOffset.x, -svgOffset.y)

            // Draw brush thickness indicator (only when actively drawing)
            if (isActivelyDrawing) {
                drawCircle(
                    color = brushColor.copy(alpha = 0.3f),
                    radius = brushThickness / 2f,
                    center = effectiveTouchPosition,
                    style = Stroke(width = 2f)
                )
            }

            // Restore canvas state after transformations
            drawContext.canvas.restore()
        }
    }
}
