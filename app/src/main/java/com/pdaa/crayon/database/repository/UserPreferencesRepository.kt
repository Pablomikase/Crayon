package com.pdaa.crayon.database.repository

import android.content.Context
import com.pdaa.crayon.data.UserPreferencesDataSource
import com.pdaa.crayon.database.CrayonDAO
import com.pdaa.crayon.database.models.UserPreferencesDB
import com.pdaa.crayon.entity.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

class UserPreferencesRepository(
    private val crayonDAO: CrayonDAO,
    private val context: Context
) : UserPreferencesDataSource {

    companion object {
        private const val TAG = "UserPreferencesRepo"
        private const val LEGACY_PREFS_NAME = "notification_prefs"
        private const val LEGACY_KEY_PERMISSION_ASKED = "permission_asked"
        const val SAVE_REMINDER_THRESHOLD = 10
    }

    override suspend fun getUserPreferences(): UserPreferences {
        return withContext(Dispatchers.IO) {
            val prefs = crayonDAO.getUserPreferences()
            if (prefs != null) {
                UserPreferences(
                    firstLaunchCompleted = prefs.firstLaunchCompleted,
                    drawingSaveCount = prefs.drawingSaveCount,
                    lastNotificationPromptSaveCount = prefs.lastNotificationPromptSaveCount
                )
            } else {
                // Create initial preferences row
                crayonDAO.upsertUserPreferences(UserPreferencesDB())
                UserPreferences()
            }
        }
    }

    override suspend fun markFirstLaunchCompleted() {
        withContext(Dispatchers.IO) {
            crayonDAO.markFirstLaunchCompleted()
            Timber.tag(TAG).d("First launch marked as completed")
        }
    }

    override suspend fun incrementDrawingSaveCount(): Int {
        return withContext(Dispatchers.IO) {
            crayonDAO.incrementDrawingSaveCount()
            val prefs = crayonDAO.getUserPreferences()
            val newCount = prefs?.drawingSaveCount ?: 1
            Timber.tag(TAG).d("Drawing save count incremented to $newCount")
            newCount
        }
    }

    override suspend fun updateLastNotificationPromptSaveCount(saveCount: Int) {
        withContext(Dispatchers.IO) {
            crayonDAO.updateLastNotificationPromptSaveCount(saveCount)
            Timber.tag(TAG).d("Last notification prompt save count updated to $saveCount")
        }
    }

    /**
     * Migrates existing SharedPreferences data to the database.
     * Call this once during app initialization.
     */
    suspend fun migrateFromSharedPreferences() {
        withContext(Dispatchers.IO) {
            val sharedPrefs = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
            val legacyPermissionAsked = sharedPrefs.getBoolean(LEGACY_KEY_PERMISSION_ASKED, false)

            if (legacyPermissionAsked) {
                // Migrate: if permission was asked before, mark first launch as completed
                val currentPrefs = crayonDAO.getUserPreferences()
                if (currentPrefs == null || !currentPrefs.firstLaunchCompleted) {
                    crayonDAO.upsertUserPreferences(
                        UserPreferencesDB(
                            id = 1,
                            firstLaunchCompleted = true,
                            drawingSaveCount = currentPrefs?.drawingSaveCount ?: 0,
                            lastNotificationPromptSaveCount = currentPrefs?.lastNotificationPromptSaveCount ?: 0
                        )
                    )
                    Timber.tag(TAG).d("Migrated legacy permission_asked=true to firstLaunchCompleted=true")
                }

                // Clear legacy preferences after migration
                sharedPrefs.edit().clear().apply()
                Timber.tag(TAG).d("Cleared legacy SharedPreferences")
            }
        }
    }
}
