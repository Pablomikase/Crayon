package com.pdaa.crayon.paintingcanvas.paintcreator.toolbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Vertical sibling of [ExpressiveBottomToolbar] used on wide layouts (tablets,
 * Chromebooks, foldables). Stacks the same controls — thickness slider, color
 * button, and tool group — into a tall column placed beside the canvas.
 */
@Composable
fun ExpressiveSideToolbar(
    modifier: Modifier = Modifier,
    thickness: Float,
    brushColor: Color,
    onThicknessChange: (Float) -> Unit,
    onThicknessChangeEnd: (Float) -> Unit = {},
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    undoEnabled: Boolean,
    redoEnabled: Boolean,
    onEraserClick: () -> Unit,
    isEraserActive: Boolean,
    onColorClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ThicknessPreviewPill(
            modifier = Modifier.fillMaxWidth(),
            thickness = thickness,
            brushColor = brushColor,
            isEraserActive = isEraserActive,
            onThicknessChange = onThicknessChange,
            onThicknessChangeEnd = onThicknessChangeEnd,
        )

        ExpressiveColorButton(
            modifier = Modifier.fillMaxWidth(),
            currentColor = brushColor,
            onClick = if (isEraserActive) onEraserClick else onColorClick,
            isDisabled = isEraserActive,
        )

        ToolGroupContainer(
            modifier = Modifier.fillMaxWidth(),
            onUndoClick = onUndoClick,
            onRedoClick = onRedoClick,
            undoEnabled = undoEnabled,
            redoEnabled = redoEnabled,
            onEraserClick = onEraserClick,
            isEraserActive = isEraserActive,
        )
    }
}
