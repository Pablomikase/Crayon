package com.pdaa.crayon.sync.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Initializes WorkManager for background drawing synchronization.
 * Sets up weekly periodic sync with WiFi-only and battery constraints.
 */
object WorkManagerInitializer {
    private const val INITIAL_SYNC_WORK_NAME = "initial_drawing_sync"

    /**
     * Schedules an immediate one-time sync with relaxed constraints.
     * Only requires network connection (WiFi or mobile data).
     * Used for initial sync when app opens for the first time.
     */
    fun scheduleInitialSync(context: Context) {
        val constraints =
            Constraints
                .Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED) // Any network (WiFi or mobile)
                .build()

        val initialSyncRequest =
            OneTimeWorkRequestBuilder<DrawingSyncWorker>()
                .setConstraints(constraints)
                .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            INITIAL_SYNC_WORK_NAME,
            ExistingWorkPolicy.KEEP, // Don't restart if already running
            initialSyncRequest,
        )
    }

    /**
     * Schedules weekly background sync with the following constraints:
     * - WiFi connection required (to avoid mobile data usage)
     * - Battery not low (to preserve battery)
     * - Device idle (to avoid impacting user experience)
     *
     * Uses KEEP policy to preserve existing schedule if already set up.
     */
    fun scheduleWeeklySync(context: Context) {
        val constraints =
            Constraints
                .Builder()
                .setRequiredNetworkType(NetworkType.UNMETERED) // WiFi only
                .setRequiresBatteryNotLow(true) // Battery > 30%
                .setRequiresDeviceIdle(true) // Device idle
                .build()

        val syncWorkRequest =
            PeriodicWorkRequestBuilder<DrawingSyncWorker>(
                repeatInterval = 7,
                repeatIntervalTimeUnit = TimeUnit.DAYS,
                flexTimeInterval = 1,
                flexTimeIntervalUnit = TimeUnit.DAYS,
            ).setConstraints(constraints)
                .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            DrawingSyncWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP, // Don't restart if already scheduled
            syncWorkRequest,
        )
    }

    /**
     * Cancels all scheduled sync work.
     * Useful for testing or if user disables background sync.
     */
    fun cancelSync(context: Context) {
        WorkManager
            .getInstance(context)
            .cancelUniqueWork(DrawingSyncWorker.WORK_NAME)
    }
}
