package com.pdaa.crayon.entity

data class UserPreferences(
    val firstLaunchCompleted: Boolean = false,
    val drawingSaveCount: Int = 0,
    val lastNotificationPromptSaveCount: Int = 0,
)
