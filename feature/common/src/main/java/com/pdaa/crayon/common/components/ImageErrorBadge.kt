package com.pdaa.crayon.common.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonIconSizes

/**
 * Material 3 Expressive error badge for failed image loads.
 * Shows a warning icon with pulsing animation to draw attention.
 * Designed for kid-friendly error communication.
 */
@Composable
fun ImageErrorBadge(modifier: Modifier = Modifier) {
    // Gentle pulse animation to draw attention
    val infiniteTransition = rememberInfiniteTransition(label = "error_pulse")

    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = CrayonAnimations.TWEEN_SLOW_MS,
                easing = androidx.compose.animation.core.FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "error_scale",
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(32.dp)
            .background(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = CircleShape,
            )
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.error,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(CrayonIconSizes.warningIcon),
        )
    }
}
