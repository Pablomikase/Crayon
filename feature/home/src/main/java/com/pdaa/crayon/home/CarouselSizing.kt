package com.pdaa.crayon.home

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass

/**
 * Preferred item width for the Material 3 multi-browse carousels on Home.
 * Scales with the current window size class so cards remain prominent on
 * tablets and Chromebooks instead of looking lost on a wider canvas.
 */
@Composable
internal fun adaptiveCarouselWidth(): Dp {
    val sizeClass = currentWindowAdaptiveInfo().windowSizeClass
    return when {
        sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> 320.dp
        sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> 260.dp
        else -> 200.dp
    }
}
