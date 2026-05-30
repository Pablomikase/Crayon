package com.pdaa.crayon.home.modes

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonAnimations
import kotlinx.coroutines.launch
import com.pdaa.crayon.ui.common.R as CommonR

private val CardWidth = 200.dp
private val CardHeight = 270.dp
private val VisualBoxSize = 150.dp
private val BorderWidth = 3.dp

/**
 * Hero card representing a play mode (blank canvas, templates, adventure).
 * Visual-first: gradient + iconic illustration + minimal text. Designed for non-readers.
 *
 * - When [PlayMode.isAvailable] is true: bouncy press scale + invokes onClick.
 * - When false: shake animation + does NOT navigate. The "soon" badge signals
 *   availability without using a punishing lock metaphor.
 */
@Composable
fun PlayModeCard(mode: PlayMode, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }
    val shake = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "card_breath_${mode.id}")
    val breath by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (mode.isAvailable) 1.02f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = CrayonAnimations.TWEEN_BREATHING_MS),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    val backgroundBrush = Brush.linearGradient(
        colors = listOf(mode.gradientStart, mode.gradientEnd),
    )

    Surface(
        modifier = modifier
            .size(width = CardWidth, height = CardHeight)
            .offset { IntOffset(x = shake.value.toInt(), y = 0) }
            .scale(scale.value * breath)
            .alpha(if (mode.isAvailable) 1f else 0.55f)
            .border(
                width = BorderWidth,
                color = mode.borderColor.copy(alpha = 0.85f),
                shape = mode.containerShape,
            )
            .pointerInput(mode.id) {
                detectTapGestures(
                    onPress = {
                        scope.launch {
                            scale.animateTo(
                                CrayonAnimations.PRESSED_SCALE,
                                CrayonAnimations.scaleSpring,
                            )
                        }
                        val released = tryAwaitRelease()
                        scope.launch {
                            scale.animateTo(1f, CrayonAnimations.scaleSpring)
                        }
                        if (released) {
                            if (mode.isAvailable) {
                                onClick()
                            } else {
                                // Shake to signal unavailability without alarming the child
                                scope.launch {
                                    val keyframes = listOf(-12f, 12f, -8f, 8f, 0f)
                                    keyframes.forEach { target ->
                                        shake.animateTo(
                                            target,
                                            spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessHigh,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    },
                )
            },
        shape = mode.containerShape,
        shadowElevation = 6.dp,
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(mode.containerShape)
                .background(brush = backgroundBrush),
        ) {
            // Translate horizontally for shake effect (only triggers when unavailable)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .scale(if (mode.isAvailable) 1f else 0.95f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier.size(VisualBoxSize),
                    contentAlignment = Alignment.Center,
                ) {
                    when (val visual = mode.visual) {
                        is PlayModeVisual.IconBadge -> {
                            IconBadgeContent(
                                iconRes = visual.resId,
                                isAvailable = mode.isAvailable,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(mode.labelRes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    if (!mode.isAvailable) {
                        Text(
                            text = stringResource(CommonR.string.play_mode_coming_soon),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IconBadgeContent(@DrawableRes iconRes: Int, isAvailable: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "icon_badge_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isAvailable) 1.08f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = CrayonAnimations.TWEEN_BREATHING_MS),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "icon_pulse",
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = if (isAvailable) 0.05f else 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = CrayonAnimations.TWEEN_BREATHING_MS),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ring_alpha",
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(118.dp)
                .scale(pulse)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = ringAlpha)),
        )
        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.95f)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .scale(pulse),
            )
        }
    }
}
