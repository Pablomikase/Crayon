package com.pdaa.crayon.database.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_preferences")
data class UserPreferencesDB(
    @PrimaryKey
    val id: Int = 1,                                // Always 1 (single row table)
    val firstLaunchCompleted: Boolean = false,      // Has first launch notification prompt been shown
    val drawingSaveCount: Int = 0,                  // Total number of drawings saved
    val lastNotificationPromptSaveCount: Int = 0   // Save count when last notification prompt was shown
)
