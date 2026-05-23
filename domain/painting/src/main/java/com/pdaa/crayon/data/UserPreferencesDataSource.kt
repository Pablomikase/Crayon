package com.pdaa.crayon.data

import com.pdaa.crayon.entity.UserPreferences

interface UserPreferencesDataSource {
    suspend fun getUserPreferences(): UserPreferences

    suspend fun markFirstLaunchCompleted()

    suspend fun incrementDrawingSaveCount(): Int

    suspend fun updateLastNotificationPromptSaveCount(saveCount: Int)
}
