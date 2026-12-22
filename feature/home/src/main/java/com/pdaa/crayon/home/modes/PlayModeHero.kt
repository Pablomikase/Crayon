package com.pdaa.crayon.home.modes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Hero section displayed at the top of HomeScreen.
 * Surfaces the main play modes (blank canvas, templates, adventure) as
 * Lottie-driven cards in a horizontally scrollable row.
 *
 * This is the primary discovery surface for non-reading kids — visuals
 * carry the meaning, not text.
 */
@Composable
fun PlayModeHero(onSelectMode: (PlayMode) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(PlayMode.ALL) { mode ->
                PlayModeCard(
                    mode = mode,
                    onClick = { onSelectMode(mode) },
                )
            }
        }
    }
}
