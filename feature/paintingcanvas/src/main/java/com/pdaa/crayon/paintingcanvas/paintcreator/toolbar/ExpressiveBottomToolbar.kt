package com.pdaa.crayon.paintingcanvas.paintcreator.toolbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Expressive Material 3 bottom toolbar for the canvas.
 *
 * Layout:
 * - Row 1: ThicknessPreviewPill (full width) - interactive slider with wavy line preview
 * - Row 2: ExpressiveColorButton (~50% width) + ToolGroupContainer (~50% width)
 */
@Composable
fun ExpressiveBottomToolbar(
    modifier: Modifier = Modifier,
    // Thickness
    thickness: Float,
    brushColor: Color,
    onThicknessChange: (Float) -> Unit,
    onThicknessChangeEnd: (Float) -> Unit = {},
    // Tools
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    redoEnabled: Boolean,
    onEraserClick: () -> Unit,
    isEraserActive: Boolean,
    // Color
    onColorClick: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Row 1: Thickness slider pill (full width)
        ThicknessPreviewPill(
            modifier = Modifier.fillMaxWidth(),
            thickness = thickness,
            brushColor = brushColor,
            onThicknessChange = onThicknessChange,
            onThicknessChangeEnd = onThicknessChangeEnd
        )

        // Row 2: Color button (left) + Tool group (right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Color picker button (left, ~50% width)
            ExpressiveColorButton(
                modifier = Modifier.weight(0.5f),
                currentColor = brushColor,
                onClick = onColorClick
            )

            // Grouped tools: Undo, Redo, Eraser (right, ~50% width)
            ToolGroupContainer(
                modifier = Modifier.weight(0.5f),
                onUndoClick = onUndoClick,
                onRedoClick = onRedoClick,
                redoEnabled = redoEnabled,
                onEraserClick = onEraserClick,
                isEraserActive = isEraserActive
            )
        }
    }
}
