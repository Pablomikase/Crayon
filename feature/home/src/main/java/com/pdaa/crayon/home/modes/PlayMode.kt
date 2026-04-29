package com.pdaa.crayon.home.modes

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.pdaa.crayon.home.R as HomeR
import com.pdaa.crayon.ui.common.R as CommonR

sealed class PlayMode(
    val id: String,
    @StringRes val labelRes: Int,
    @RawRes val lottieAsset: Int,
    val gradientStart: Color,
    val gradientEnd: Color,
    val isAvailable: Boolean = true
) {
    object BlankCanvas : PlayMode(
        id = "blank",
        labelRes = CommonR.string.play_mode_blank_label,
        lottieAsset = HomeR.raw.mode_blank,
        gradientStart = Color(0xFFB388FF),
        gradientEnd = Color(0xFF7C4DFF)
    )

    object Templates : PlayMode(
        id = "templates",
        labelRes = CommonR.string.play_mode_templates_label,
        lottieAsset = HomeR.raw.mode_templates,
        gradientStart = Color(0xFF80D8FF),
        gradientEnd = Color(0xFF40C4FF)
    )

    object Adventure : PlayMode(
        id = "adventure",
        labelRes = CommonR.string.play_mode_adventure_label,
        lottieAsset = HomeR.raw.mode_adventure,
        gradientStart = Color(0xFFFFD180),
        gradientEnd = Color(0xFFFFAB40),
        isAvailable = false
    )

    companion object {
        val ALL: List<PlayMode> = listOf(BlankCanvas, Templates, Adventure)
    }
}
