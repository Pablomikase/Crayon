package com.pdaa.crayon.home.modes

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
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
    val isAvailable: Boolean = true
) {
    object BlankCanvas : PlayMode(
        id = "blank",
        labelRes = CommonR.string.play_mode_blank_label,
        visual = PlayModeVisual.IconBadge(HomeR.drawable.ic_free_drawing),
        gradientStart = Color(0xFFB388FF),
        gradientEnd = Color(0xFF7C4DFF),
        containerShape = RoundedCornerShape(
            topStart = 40.dp,
            topEnd = 16.dp,
            bottomEnd = 40.dp,
            bottomStart = 16.dp
        ),
        borderColor = Color(0xFF7C4DFF)
    )

    object Templates : PlayMode(
        id = "templates",
        labelRes = CommonR.string.play_mode_templates_label,
        visual = PlayModeVisual.IconBadge(HomeR.drawable.ic_painting_drawing),
        gradientStart = Color(0xFF80D8FF),
        gradientEnd = Color(0xFF40C4FF),
        containerShape = RoundedCornerShape(percent = 50),
        borderColor = Color(0xFF40C4FF)
    )

    object Adventure : PlayMode(
        id = "adventure",
        labelRes = CommonR.string.play_mode_adventure_label,
        visual = PlayModeVisual.IconBadge(HomeR.drawable.ic_painting_stories),
        gradientStart = Color(0xFFFFD180),
        gradientEnd = Color(0xFFFFAB40),
        containerShape = CutCornerShape(
            topStart = 36.dp,
            topEnd = 12.dp,
            bottomEnd = 36.dp,
            bottomStart = 12.dp
        ),
        borderColor = Color(0xFFFFAB40),
        isAvailable = false
    )

    companion object {
        val ALL: List<PlayMode> = listOf(BlankCanvas, Templates, Adventure)
    }
}
