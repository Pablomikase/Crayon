package com.pdaa.crayon.paintings

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonIconSizes

/**
 * Badge component that displays a sparkle emoji with pulsing animation
 * Used to indicate paintings created within the last 24 hours
 *
 * @param modifier Optional modifier for positioning and additional styling
 */
@Composable
fun NewBadge(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "new_badge_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = CrayonAnimations.TWEEN_BADGE_PULSE_MS),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "badge_scale",
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(32.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f))
            .border(
                width = 2.dp,
                color = Color.White,
                shape = MaterialTheme.shapes.small,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(CrayonIconSizes.chipIcon),
        )
    }
}

/**
 * Determines if a painting should be considered "new"
 * A painting is new if it was created within the last 24 hours
 *
 * @param createdAt Timestamp (in milliseconds) when the painting was created
 * @return true if the painting is less than 24 hours old, false otherwise
 */
fun isNewPainting(createdAt: Long): Boolean {
    val now = System.currentTimeMillis()
    val twentyFourHours = 24 * 60 * 60 * 1000L
    return (now - createdAt) < twentyFourHours
}
