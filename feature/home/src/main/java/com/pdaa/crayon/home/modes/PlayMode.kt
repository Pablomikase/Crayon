package com.pdaa.crayon.home.modes

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonColors
import com.pdaa.crayon.home.R as HomeR
import com.pdaa.crayon.ui.common.R as CommonR

sealed class PlayModeVisual {
    data class IconBadge(@DrawableRes val resId: Int) : PlayModeVisual()
}

sealed class PlayMode(
    val id: String,
    @StringRes val labelRes: Int,
    val visual: PlayModeVisual,
    val gradientStart: Color,
    val gradientEnd: Color,
    val containerShape: Shape,
    val borderColor: Color,
    val isAvailable: Boolean = true,
) {
    object BlankCanvas : PlayMode(
        id = "blank",
        labelRes = CommonR.string.play_mode_blank_label,
        visual = PlayModeVisual.IconBadge(HomeR.drawable.ic_free_drawing),
        gradientStart = CrayonColors.PlayMode.blankCanvasGradientStart,
        gradientEnd = CrayonColors.PlayMode.blankCanvasGradientEnd,
        containerShape =
        RoundedCornerShape(
            topStart = 40.dp,
            topEnd = 16.dp,
            bottomEnd = 40.dp,
            bottomStart = 16.dp,
        ),
        borderColor = CrayonColors.PlayMode.blankCanvasBorder,
    )

    object Templates : PlayMode(
        id = "templates",
        labelRes = CommonR.string.play_mode_templates_label,
        visual = PlayModeVisual.IconBadge(HomeR.drawable.ic_painting_drawing),
        gradientStart = CrayonColors.PlayMode.templatesGradientStart,
        gradientEnd = CrayonColors.PlayMode.templatesGradientEnd,
        containerShape = RoundedCornerShape(percent = 50),
        borderColor = CrayonColors.PlayMode.templatesBorder,
    )

    object Adventure : PlayMode(
        id = "adventure",
        labelRes = CommonR.string.play_mode_adventure_label,
        visual = PlayModeVisual.IconBadge(HomeR.drawable.ic_painting_stories),
        gradientStart = CrayonColors.PlayMode.adventureGradientStart,
        gradientEnd = CrayonColors.PlayMode.adventureGradientEnd,
        containerShape =
        CutCornerShape(
            topStart = 36.dp,
            topEnd = 12.dp,
            bottomEnd = 36.dp,
            bottomStart = 12.dp,
        ),
        borderColor = CrayonColors.PlayMode.adventureBorder,
        isAvailable = false,
    )

    companion object {
        val ALL: List<PlayMode> = listOf(BlankCanvas, Templates, Adventure)
    }
}
