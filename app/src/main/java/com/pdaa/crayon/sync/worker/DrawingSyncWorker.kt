package com.pdaa.crayon.sync.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pdaa.crayon.domain.sync.data.DrawingSyncManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * WorkManager worker that performs background synchronization of remote drawings.
 * Runs weekly with WiFi-only constraint to minimize data usage and battery impact.
 */
class DrawingSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val syncManager: DrawingSyncManager by inject()

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting background sync...")

        return try {
            // Perform sync
            val syncResult = syncManager.syncDrawings(forceSync = false)

            if (syncResult.success) {
                Log.i(
                    TAG,
                    "Sync completed successfully: " +
                            "${syncResult.newDrawingsCount} new, " +
                            "${syncResult.updatedDrawingsCount} updated, " +
                            "${syncResult.failedDrawingsCount} failed"
                )
                Result.success()
            } else {
                Log.w(TAG, "Sync completed with errors: ${syncResult.error}")
                // Retry on failure (WorkManager will handle backoff)
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sync failed with exception: ${e.message}", e)
            // Retry on exception
            Result.retry()
        }
    }

    companion object {
        const val TAG = "DrawingSyncWorker"
        const val WORK_NAME = "drawing_sync_work"
    }
}
