package com.pdaa.crayon.paintingcanvas.paintcreator.toolbar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonShapes
import kotlin.math.sin

private const val MIN_THICKNESS = 10f
private const val MAX_THICKNESS = 75f
private const val THUMB_WIDTH_DP = 12f
private const val HORIZONTAL_PADDING_DP = 16f

// Visual thickness range for the wavy line preview (scaled to fit within track)
private const val VISUAL_MIN_THICKNESS = 3f
private const val VISUAL_MAX_THICKNESS = 18f

// Wave animation parameters
private const val WAVE_COUNT = 3f
private const val BASE_AMPLITUDE_MULTIPLIER = 1.0f
private const val PULSE_AMPLITUDE_MULTIPLIER = 1.8f

/**
 * A pill-shaped slider component for adjusting brush thickness.
 *
 * The user can drag horizontally to adjust the thickness value.
 * The active portion (left of thumb) shows an animated wavy line
 * that demonstrates the current brush thickness.
 *
 * @param thickness Current thickness value (10f..75f)
 * @param brushColor Color used for the wavy line preview
 * @param onThicknessChange Callback when thickness value changes (called during drag for UI updates)
 * @param onThicknessChangeEnd Callback when interaction ends with final value (for analytics)
 */
@Composable
fun ThicknessPreviewPill(
    modifier: Modifier = Modifier,
    thickness: Float,
    brushColor: Color,
    isEraserActive: Boolean = false,
    onThicknessChange: (Float) -> Unit,
    onThicknessChangeEnd: (Float) -> Unit = {},
) {
    // Track if we should trigger the post-interaction pulse
    var shouldPulse by remember { mutableStateOf(false) }

    // Animated amplitude multiplier - pulses after interaction ends
    // Uses low damping for expressive bounce effect (Material 3 Expressive spring physics)
    val amplitudeMultiplier by animateFloatAsState(
        targetValue = if (shouldPulse) PULSE_AMPLITUDE_MULTIPLIER else BASE_AMPLITUDE_MULTIPLIER,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        finishedListener = {
            // Reset pulse state after animation completes
            if (shouldPulse) shouldPulse = false
        },
        label = "amplitude_pulse",
    )

    // Infinite animation for the wavy line phase offset
    val infiniteTransition = rememberInfiniteTransition(label = "wavy_line_transition")
    val phaseOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = CrayonAnimations.WAVY_LINE_DURATION_MS,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wavy_phase",
    )

    // Colors from theme - use neutral tones when eraser is active
    val pillBackgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val eraserLineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val effectiveLineColor by animateColorAsState(
        targetValue = if (isEraserActive) eraserLineColor else brushColor,
        animationSpec = CrayonAnimations.colorTween,
        label = "line_color",
    )
    val activeBackgroundColor by animateColorAsState(
        targetValue = if (isEraserActive) {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)
        } else {
            brushColor.copy(alpha = 0.3f)
        },
        animationSpec = CrayonAnimations.colorTween,
        label = "active_bg_color",
    )

    // Track current drag position for smooth updates during drag
    var currentThickness by remember(thickness) { mutableFloatStateOf(thickness) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = CrayonShapes.toolbarPill,
        color = pillBackgroundColor,
        shadowElevation = 3.dp,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val paddingPx = HORIZONTAL_PADDING_DP * density
                        val thumbWidthPx = THUMB_WIDTH_DP * density
                        val trackWidth = size.width - (2 * paddingPx) - thumbWidthPx

                        val normalizedX = ((offset.x - paddingPx - thumbWidthPx / 2) / trackWidth)
                            .coerceIn(0f, 1f)
                        val newThickness = MIN_THICKNESS + normalizedX * (MAX_THICKNESS - MIN_THICKNESS)
                        currentThickness = newThickness
                        onThicknessChange(newThickness)
                        onThicknessChangeEnd(newThickness)
                        // Trigger post-interaction pulse animation
                        shouldPulse = true
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            val paddingPx = HORIZONTAL_PADDING_DP * density
                            val thumbWidthPx = THUMB_WIDTH_DP * density
                            val trackWidth = size.width - (2 * paddingPx) - thumbWidthPx

                            val normalizedX = ((offset.x - paddingPx - thumbWidthPx / 2) / trackWidth)
                                .coerceIn(0f, 1f)
                            val newThickness = MIN_THICKNESS + normalizedX * (MAX_THICKNESS - MIN_THICKNESS)
                            currentThickness = newThickness
                            onThicknessChange(newThickness)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val paddingPx = HORIZONTAL_PADDING_DP * density
                            val thumbWidthPx = THUMB_WIDTH_DP * density
                            val trackWidth = size.width - (2 * paddingPx) - thumbWidthPx

                            val normalizedX = ((change.position.x - paddingPx - thumbWidthPx / 2) / trackWidth)
                                .coerceIn(0f, 1f)
                            val newThickness = MIN_THICKNESS + normalizedX * (MAX_THICKNESS - MIN_THICKNESS)
                            currentThickness = newThickness
                            onThicknessChange(newThickness)
                        },
                        onDragEnd = {
                            onThicknessChangeEnd(currentThickness)
                            // Trigger post-interaction pulse animation
                            shouldPulse = true
                        },
                        onDragCancel = {
                            // Also pulse on cancel for feedback
                            shouldPulse = true
                        },
                    )
                },
        ) {
            val width = size.width
            val height = size.height
            val centerY = height / 2f

            val paddingPx = HORIZONTAL_PADDING_DP * density
            val thumbWidthPx = THUMB_WIDTH_DP * density

            // Calculate track dimensions
            val trackLeft = paddingPx
            val trackRight = width - paddingPx
            val trackWidth = trackRight - trackLeft - thumbWidthPx
            val trackHeight = height - 16.dp.toPx() // Some vertical padding
            val trackTop = (height - trackHeight) / 2f
            val trackCornerRadius = CornerRadius(trackHeight / 2f)

            // Calculate thumb position based on current thickness
            val normalizedThickness = (currentThickness - MIN_THICKNESS) / (MAX_THICKNESS - MIN_THICKNESS)
            val thumbX = trackLeft + (normalizedThickness * trackWidth)

            // 1. Draw inactive track (full length background)
            drawRoundRect(
                color = inactiveTrackColor,
                topLeft = Offset(trackLeft, trackTop),
                size = Size(trackRight - trackLeft, trackHeight),
                cornerRadius = trackCornerRadius,
            )

            // 2. Draw active track with wavy line (clipped with rounded edge)
            val activeClipPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = trackLeft,
                        top = trackTop,
                        right = thumbX + thumbWidthPx / 2 + trackCornerRadius.x,
                        bottom = trackTop + trackHeight,
                        cornerRadius = trackCornerRadius,
                    ),
                )
            }

            clipPath(activeClipPath) {
                // Active background
                drawRoundRect(
                    color = activeBackgroundColor,
                    topLeft = Offset(trackLeft, trackTop),
                    size = Size(trackRight - trackLeft, trackHeight),
                    cornerRadius = trackCornerRadius,
                )

                // Wavy line with animated amplitude (pulses after interaction)
                val wavyPath = Path()
                val wavyLeft = trackLeft + 12.dp.toPx()
                val wavyRight = trackRight - thumbWidthPx - 12.dp.toPx()
                val wavyWidth = wavyRight - wavyLeft
                val baseAmplitude = trackHeight * 0.2f
                val amplitude = baseAmplitude * amplitudeMultiplier // Animated amplitude
                val wavelength = wavyWidth / WAVE_COUNT
                val steps = 100

                wavyPath.moveTo(wavyLeft, centerY + amplitude * sin(phaseOffset))

                for (i in 1..steps) {
                    val x = wavyLeft + (i.toFloat() / steps) * wavyWidth
                    val y = centerY + amplitude * sin(
                        ((x - wavyLeft) / wavelength) * 2f * Math.PI.toFloat() + phaseOffset,
                    )
                    wavyPath.lineTo(x, y)
                }

                // Map actual thickness (10-75) to visual thickness (3-18)
                val normalizedValue = (currentThickness - MIN_THICKNESS) / (MAX_THICKNESS - MIN_THICKNESS)
                val visualThickness =
                    VISUAL_MIN_THICKNESS + normalizedValue * (VISUAL_MAX_THICKNESS - VISUAL_MIN_THICKNESS)

                drawPath(
                    path = wavyPath,
                    color = effectiveLineColor,
                    style = Stroke(
                        width = visualThickness,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}
