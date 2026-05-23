package com.pdaa.crayon.paintingcanvas.paintcreator.toolbar

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom icon set for Crayon drawing tools.
 */
object CrayonIcons {
    /**
     * Material Symbols "ink_eraser" icon (24dp, filled).
     * A proper eraser shape instead of the backspace icon.
     */
    val InkEraser: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "InkEraser",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 960f,
                viewportHeight = 960f,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(690f, 720f)
                    horizontalLineToRelative(190f)
                    verticalLineToRelative(80f)
                    horizontalLineTo(610f)
                    lineToRelative(80f, -80f)
                    close()
                    moveTo(212f, 800f)
                    lineToRelative(-92f, -92f)
                    quadToRelative(-12f, -12f, -12f, -28f)
                    reflectiveQuadToRelative(12f, -28f)
                    lineToRelative(348f, -348f)
                    quadToRelative(12f, -12f, 28f, -12f)
                    reflectiveQuadToRelative(28f, 12f)
                    lineToRelative(200f, 200f)
                    quadToRelative(12f, 12f, 12f, 28f)
                    reflectiveQuadToRelative(-12f, 28f)
                    lineTo(436f, 800f)
                    horizontalLineTo(212f)
                    close()
                    moveTo(320f, 720f)
                    horizontalLineToRelative(100f)
                    lineToRelative(192f, -192f)
                    lineToRelative(-144f, -144f)
                    lineToRelative(-252f, 252f)
                    lineToRelative(104f, 84f)
                    close()
                }
            }.build()
    }
}
