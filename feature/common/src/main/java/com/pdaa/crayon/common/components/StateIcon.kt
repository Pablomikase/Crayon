package com.pdaa.crayon.common.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val DefaultStateIconSize = 72.dp

/**
 * Large decorative icon used to mark an empty, error or placeholder state.
 * Replaces emoji glyphs so the state is drawn the same way on every device.
 * It is decorative: the state's title carries the accessible meaning.
 */
@Composable
fun StateIcon(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    size: Dp = DefaultStateIconSize,
) {
    Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = tint,
        modifier = modifier.size(size),
    )
}
