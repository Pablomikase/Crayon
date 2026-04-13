package com.pdaa.crayon.notifications

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.pdaa.crayon.data.UserPreferencesDataSource

/**
 * Manages notification permission state and persistence.
 * Centralizes the logic for determining when to show the permission dialog.
 */
class NotificationPermissionManager(
    private val context: Context,
    private val userPreferencesDataSource: UserPreferencesDataSource
) {

    companion object {
        private const val SAVE_REMINDER_THRESHOLD = 10
    }

    /**
     * Checks if notification permission is already granted.
     * On Android 12 and below, notifications are always enabled by default.
     */
    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // Notifications enabled by default on Android 12 and below
            true
        }
    }

    /**
     * Checks if we should show the first launch notification permission dialog.
     * Returns true only if:
     * - Running on Android 13+ (requires runtime permission)
     * - Permission not already granted
     * - First launch hasn't been completed yet
     */
    suspend fun shouldShowFirstLaunchDialog(): Boolean {
        // Not needed on Android 12 and below
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return false
        }

        // Already has permission
        if (hasNotificationPermission()) {
            return false
        }

        // Check if first launch has already been completed
        val prefs = userPreferencesDataSource.getUserPreferences()
        return !prefs.firstLaunchCompleted
    }

    /**
     * Checks if we should show the save reminder notification dialog.
     * Shows reminder every 10 saves if permission is not granted.
     * Returns true only if:
     * - Running on Android 13+ (requires runtime permission)
     * - Permission not already granted
     * - (current save count - last prompt save count) >= 10
     */
    suspend fun shouldShowSaveReminderDialog(): Boolean {
        // Not needed on Android 12 and below
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return false
        }

        // Already has permission
        if (hasNotificationPermission()) {
            return false
        }

        val prefs = userPreferencesDataSource.getUserPreferences()
        return (prefs.drawingSaveCount - prefs.lastNotificationPromptSaveCount) >= SAVE_REMINDER_THRESHOLD
    }

    /**
     * Marks the first launch notification prompt as completed.
     * Call this after showing the first launch dialog.
     */
    suspend fun markFirstLaunchCompleted() {
        userPreferencesDataSource.markFirstLaunchCompleted()
    }

    /**
     * Updates the last notification prompt save count to the current save count.
     * Call this after showing the save reminder dialog.
     */
    suspend fun markNotificationPromptShown() {
        val prefs = userPreferencesDataSource.getUserPreferences()
        userPreferencesDataSource.updateLastNotificationPromptSaveCount(prefs.drawingSaveCount)
    }
}
