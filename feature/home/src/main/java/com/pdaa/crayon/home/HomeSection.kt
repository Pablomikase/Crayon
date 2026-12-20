package com.pdaa.crayon.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.pdaa.crayon.common.theme.CrayonAnimations

// Must stay below the gap between sections so that a falling section never covers its neighbor.
private val FallDistance = 24.dp

// How far shadows and press or breathing effects may reach outside a section.
private val LayerOutset = 24.dp

/**
 * A Home section that falls into place when [visible] becomes true.
 *
 * The section always takes its final space and only its layer is animated, so the layout never
 * moves and nothing is clipped. While hidden it ignores touches.
 */
@Composable
internal fun HomeSection(
    visible: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = CrayonAnimations.gentleSpring,
        label = "home_section_entrance",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .outsetLayerBounds(LayerOutset)
            .graphicsLayer {
                // The spring overshoots 1, which gives the landing bounce.
                translationY = (progress - 1f) * FallDistance.toPx()
                alpha = progress.coerceIn(0f, 1f)
            }
            .padding(LayerOutset)
            .testTag(testTag)
            .then(if (visible) Modifier else Modifier.ignoreTouches()),
    ) {
        content()
    }
}

/**
 * Makes the layers that follow larger than the content by [outset] on every side, without changing
 * the space taken in the parent. A fading layer is drawn into a buffer of its own size, which would
 * otherwise cut off shadows. Must be paired with a padding of the same [outset] after the layer.
 */
private fun Modifier.outsetLayerBounds(outset: Dp): Modifier = layout { measurable, constraints ->
    val extra = outset.roundToPx() * 2
    val placeable = measurable.measure(constraints.offset(horizontal = extra, vertical = extra))
    layout(placeable.width - extra, placeable.height - extra) {
        placeable.place(-extra / 2, -extra / 2)
    }
}

private fun Modifier.ignoreTouches(): Modifier = pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
        }
    }
}
