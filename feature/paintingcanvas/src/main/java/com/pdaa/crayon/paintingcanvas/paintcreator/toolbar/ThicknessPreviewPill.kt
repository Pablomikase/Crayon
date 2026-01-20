package com.pdaa.crayon.paintingcanvas.paintcreator.toolbar

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LineWeight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonShapes
import kotlin.math.sin

/**
 * A pill-shaped component that shows a thickness control button on the left
 * and a wavy line preview on the right that demonstrates the current brush thickness.
 *
 * The wavy line animates continuously to provide visual feedback.
 */
@Composable
fun ThicknessPreviewPill(
    modifier: Modifier = Modifier,
    thickness: Float,
    brushColor: Color,
    onThicknessClick: () -> Unit
) {
    // Infinite animation for the wavy line phase offset
    val infiniteTransition = rememberInfiniteTransition(label = "wavy_line_transition")
    val phaseOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = CrayonAnimations.WAVY_LINE_DURATION_MS,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavy_phase"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = CrayonShapes.toolbarPill,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thickness button
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondary,
                onClick = onThicknessClick
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LineWeight,
                        contentDescription = stringResource(
                            id = com.pdaa.crayon.ui.common.R.string.thickness_label
                        ),
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }

            // Wavy line preview
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                val width = size.width
                val height = size.height
                val centerY = height / 2f

                // Create wavy path
                val path = Path()
                val amplitude = height * 0.25f // Wave amplitude
                val wavelength = width / 3f // Number of waves
                val steps = 100

                path.moveTo(0f, centerY + amplitude * sin(phaseOffset))

                for (i in 1..steps) {
                    val x = (i.toFloat() / steps) * width
                    val y = centerY + amplitude * sin(
                        (x / wavelength) * 2f * Math.PI.toFloat() + phaseOffset
                    )
                    path.lineTo(x, y)
                }

                // Draw the wavy line with current brush settings
                drawPath(
                    path = path,
                    color = brushColor,
                    style = Stroke(
                        width = thickness.coerceIn(5f, 30f), // Clamp for preview
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}
