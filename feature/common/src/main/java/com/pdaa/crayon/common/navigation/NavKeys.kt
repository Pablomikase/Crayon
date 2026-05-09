package com.pdaa.crayon.common.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object DashboardKey : NavKey

@Serializable
data class CanvasKey(val drawingId: String?) : NavKey

@Serializable
data class PaintingsListDetailKey(val initialPaintingId: String? = null) : NavKey

@Serializable
data object HomeKey : NavKey

@Serializable
data object DrawingsKey : NavKey

@Serializable
data object PaintingsKey : NavKey

@Serializable
data object SettingsKey : NavKey
