package com.pdaa.crayon.paintingcanvas.paintcreator.toolbar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonAnimations
import kotlinx.coroutines.launch

/**
 * A large circular button for opening the color picker.
 * Features the current brush color as background with automatic contrast icon color.
 * Includes spring scale animation on press.
 */
@Composable
fun ExpressiveColorButton(
    modifier: Modifier = Modifier,
    currentColor: Color,
    onClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }

    // Determine icon color based on background luminance for contrast
    val iconColor = if (currentColor.luminance() > 0.5f) {
        Color.Black.copy(alpha = 0.7f)
    } else {
        Color.White.copy(alpha = 0.9f)
    }

    Surface(
        modifier = modifier
            .size(64.dp)
            .scale(scale.value)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        scope.launch {
                            scale.animateTo(
                                CrayonAnimations.TOOLBAR_PRESSED_SCALE,
                                CrayonAnimations.toolbarPressSpring
                            )
                        }
                        val released = tryAwaitRelease()
                        scope.launch {
                            scale.animateTo(
                                CrayonAnimations.DEFAULT_SCALE,
                                CrayonAnimations.toolbarPressSpring
                            )
                        }
                        if (released) onClick()
                    }
                )
            },
        shape = CircleShape,
        color = currentColor,
        shadowElevation = 6.dp,
        border = BorderStroke(3.dp, MaterialTheme.colorScheme.surface)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(64.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Palette,
                contentDescription = stringResource(
                    id = com.pdaa.crayon.ui.common.R.string.color_picker_description
                ),
                tint = iconColor,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
