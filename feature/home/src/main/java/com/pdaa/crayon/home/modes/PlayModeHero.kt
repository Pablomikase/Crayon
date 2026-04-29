package com.pdaa.crayon.home.modes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.TextEffects
import com.pdaa.crayon.common.theme.withGradient
import com.pdaa.crayon.ui.common.R as CommonR

/**
 * Hero section displayed at the top of HomeScreen.
 * Surfaces the main play modes (blank canvas, templates, adventure) as
 * Lottie-driven cards in a horizontally scrollable row.
 *
 * This is the primary discovery surface for non-reading kids — visuals
 * carry the meaning, not text.
 */
@Composable
fun PlayModeHero(
    onSelectMode: (PlayMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(CommonR.string.play_mode_hero_title),
            style = MaterialTheme.typography.headlineMedium.withGradient(
                TextEffects.playfulGradient(
                    primary = MaterialTheme.colorScheme.primary,
                    secondary = MaterialTheme.colorScheme.tertiary
                )
            ),
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp)
                .graphicsLayer { rotationZ = -1.5f }
        )

        Spacer(modifier = Modifier.height(4.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(PlayMode.ALL) { mode ->
                PlayModeCard(
                    mode = mode,
                    onClick = { onSelectMode(mode) }
                )
            }
        }
    }
}
