package com.pdaa.crayon.sync.repository

import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.domain.sync.data.DrawingSyncManager
import com.pdaa.crayon.domain.sync.data.ManifestDataSource
import com.pdaa.crayon.domain.sync.data.RemoteDrawingDataSource
import com.pdaa.crayon.domain.sync.entity.DrawingManifest
import com.pdaa.crayon.domain.sync.entity.RemoteDrawing
import com.pdaa.crayon.domain.sync.entity.SyncResult
import com.pdaa.crayon.domain.sync.entity.SyncStatus
import com.pdaa.crayon.domain.sync.entity.UpdateCheckResult
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.remoteconfig.RemoteConfigRepository
import com.pdaa.crayon.sync.download.ThumbnailDownloader
import com.pdaa.crayon.sync.storage.FileStorage
import com.pdaa.crayon.sync.storage.ThumbnailCacheMigration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber

/**
 * Main orchestrator for drawing synchronization.
 * Coordinates manifest fetching, drawing downloads, database updates, and progress tracking.
 */
class DrawingSyncManagerImpl(
    private val manifestDataSource: ManifestDataSource,
    private val remoteDrawingDataSource: RemoteDrawingDataSource,
    private val localDrawingDataSource: DrawingLocalDataSource,
    private val thumbnailDownloader: ThumbnailDownloader,
    private val fileStorage: FileStorage,
    private val thumbnailCacheMigration: ThumbnailCacheMigration,
    private val remoteConfigRepository: RemoteConfigRepository,
    private val analytics: AnalyticsManager,
) : DrawingSyncManager {

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.NOT_SYNCED)
    override fun observeSyncStatus(): Flow<SyncStatus> = _syncStatus.asStateFlow()

    // In-process serialization for sync entries. DashboardViewModel and
    // WorkManagerInitializer both trigger syncDrawings on app launch and would
    // otherwise race. Holding this mutex around the whole entry point makes
    // concurrent callers queue up and run one at a time. This fully replaces the
    // old DB-backed `syncInProgress` flag, which could get stuck at true after a
    // mid-sync process death and permanently abort every future sync.
    private val syncMutex = Mutex()

    override suspend fun syncDrawings(forceSync: Boolean): SyncResult = syncMutex.withLock {
        try {
            Timber.d("DrawingSyncManager: ===== SYNC PROCESS STARTED =====")
            Timber.d("DrawingSyncManager: forceSync = $forceSync")

            // One-time migration: wipes thumbnail cache once per APK upgrade
            // to recover users stuck with stale local files. The flag is
            // committed only after a successful sync (below) so a failed
            // attempt retries on the next launch instead of leaving an empty
            // cache.
            val migrationPending = thumbnailCacheMigration.isPending()
            if (migrationPending) {
                thumbnailCacheMigration.purge()
            }
            val effectiveForceSync = forceSync || migrationPending

            // Concurrent callers are already serialized by [syncMutex] above, so
            // there is no DB-backed "in progress" flag to check — that flag could
            // get stuck at true if the process died mid-sync and permanently
            // aborted every future sync (see MIGRATION_10_11).
            _syncStatus.value = SyncStatus.DOWNLOADING

            // Step 1: Fetch manifest
            Timber.d("DrawingSyncManager: Fetching remote manifest...")
            val manifest = try {
                val result = manifestDataSource.fetchRemoteManifest()
                Timber.d("DrawingSyncManager: Manifest fetched successfully!")
                Timber.d("DrawingSyncManager: Manifest version = ${result.version}")
                Timber.d("DrawingSyncManager: Manifest categories count = ${result.categories.size}")
                Timber.d("DrawingSyncManager: Manifest drawings count = ${result.drawings.size}")
                result
            } catch (e: Exception) {
                Timber.e(e, "DrawingSyncManager: Failed to fetch manifest")
                _syncStatus.value = SyncStatus.FAILED
                return SyncResult(
                    success = false,
                    newDrawingsCount = 0,
                    updatedDrawingsCount = 0,
                    failedDrawingsCount = 0,
                    error = "Failed to fetch manifest: ${e.message}",
                )
            }

            // Save categories to database
            Timber.d("DrawingSyncManager: Saving ${manifest.categories.size} categories to database...")
            try {
                localDrawingDataSource.saveCategories(manifest.categories)
                Timber.d("DrawingSyncManager: Categories saved successfully")
            } catch (e: Exception) {
                Timber.e(e, "DrawingSyncManager: Failed to save categories (non-fatal)")
                // Non-fatal - continue sync even if category save fails
            }

            // Step 3: Check if update is needed
            val currentVersion = manifestDataSource.getCurrentManifestVersion()
            Timber.d("DrawingSyncManager: Current local version = $currentVersion")
            Timber.d("DrawingSyncManager: Remote manifest version = ${manifest.version}")

            // Remote Config can mandate a minimum content version. When the local
            // manifest is below it, force the sync through even if the remote
            // number didn't advance — a server-side recovery lever for clients
            // that got stuck or missed an update (independent of FCM).
            val minManifestVersion = readMinManifestVersion()
            val belowRemoteMinimum = currentVersion < minManifestVersion
            if (belowRemoteMinimum) {
                Timber.i(
                    "DrawingSyncManager: Remote Config min_manifest_version=$minManifestVersion " +
                        "> local $currentVersion, forcing sync",
                )
                analytics.logSyncTriggered(triggerType = "remote_config_min_manifest")
            }

            if (!effectiveForceSync && !belowRemoteMinimum && manifest.version <= currentVersion) {
                Timber.i("DrawingSyncManager: No update needed (remote: ${manifest.version}, local: $currentVersion)")
                _syncStatus.value = SyncStatus.SYNCED
                return SyncResult(
                    success = true,
                    newDrawingsCount = 0,
                    updatedDrawingsCount = 0,
                    failedDrawingsCount = 0,
                    error = null,
                )
            }

            Timber.i("DrawingSyncManager: Update available! Syncing drawings...")

            // Step 4: Download and sync drawings
            Timber.d("DrawingSyncManager: Syncing ${manifest.drawings.size} drawings to database...")
            val result = syncDrawingsFromManifest(manifest)

            // Step 5: Update manifest version if sync was successful
            if (result.success) {
                Timber.i("DrawingSyncManager: Sync successful! Updating manifest version to ${manifest.version}")
                manifestDataSource.updateManifestVersion(manifest.version)
                manifestDataSource.updateLastSyncTimestamp(System.currentTimeMillis())
                if (migrationPending) {
                    thumbnailCacheMigration.markComplete()
                }
                _syncStatus.value = SyncStatus.SYNCED
                Timber.d("DrawingSyncManager: Manifest version updated successfully")
            } else {
                Timber.e("DrawingSyncManager: Sync failed: ${result.error}")
                _syncStatus.value = SyncStatus.FAILED
            }

            Timber.d("DrawingSyncManager: ===== SYNC PROCESS COMPLETED =====")
            return result
        } catch (e: Exception) {
            Timber.e(e, "DrawingSyncManager: Exception during sync")
            _syncStatus.value = SyncStatus.FAILED
            return SyncResult(
                success = false,
                newDrawingsCount = 0,
                updatedDrawingsCount = 0,
                failedDrawingsCount = 0,
                error = "Sync failed: ${e.message}",
            )
        }
    }

    /**
     * Reads the Remote Config minimum manifest version. Never throws: any
     * failure (offline, SDK error) falls back to 0 so sync proceeds normally.
     */
    private suspend fun readMinManifestVersion(): Long = try {
        remoteConfigRepository.loadMinManifestVersion()
    } catch (e: Exception) {
        Timber.w(e, "DrawingSyncManager: Failed to read min_manifest_version, ignoring")
        0L
    }

    private suspend fun syncDrawingsFromManifest(manifest: DrawingManifest): SyncResult {
        try {
            Timber.d("DrawingSyncManager: Getting existing remote drawings from DB...")
            // Get existing remote drawings from database (non-blocking)
            val existingChecksums = localDrawingDataSource.getRemoteDrawingChecksums()
            val existingDrawingIds = existingChecksums.keys
            Timber.d("DrawingSyncManager: Found ${existingDrawingIds.size} existing remote drawings")

            // Detect drawings whose content changed under the same id (URL stays
            // but checksum differs). The local SVG/thumbnail files are still
            // the old bytes — invalidate them so ThumbnailDownloader re-fetches.
            val changedDrawings = manifest.drawings.filter { remote ->
                val previous = existingChecksums[remote.id]?.checksum
                previous != null && previous != remote.checksum
            }
            if (changedDrawings.isNotEmpty()) {
                Timber.i(
                    "DrawingSyncManager: ${changedDrawings.size} drawings changed content, " +
                        "purging local cache: ${changedDrawings.map { it.id }}",
                )
                changedDrawings.forEach { drawing ->
                    fileStorage.deleteDrawing(drawing.id, drawing.category)
                }
            }

            // Detect drawings the backend retired from the manifest. Without
            // this step, removed drawings linger in the DB and in the local
            // file cache forever — users keep seeing dibujos the team meant
            // to take down.
            val manifestIds = manifest.drawings.mapTo(mutableSetOf()) { it.id }
            val orphanIds = existingDrawingIds - manifestIds
            if (orphanIds.isNotEmpty()) {
                Timber.i(
                    "DrawingSyncManager: ${orphanIds.size} orphan drawings to remove: $orphanIds",
                )
                orphanIds.forEach { id ->
                    val category = existingChecksums[id]?.category ?: return@forEach
                    fileStorage.deleteDrawing(id, category)
                }
                localDrawingDataSource.deleteRemoteDrawings(orphanIds.toList())
            }

            // Convert manifest drawings to Drawing entities with remote URLs
            Timber.d(
                "DrawingSyncManager: Converting ${manifest.drawings.size} manifest drawings to Drawing entities...",
            )
            val drawings = manifest.drawings.map { remoteDrawing ->
                val isNew = !existingDrawingIds.contains(remoteDrawing.id)
                remoteDrawingToDrawing(remoteDrawing, isNew)
            }

            val newDrawingsCount = drawings.count { !existingDrawingIds.contains(it.id) }
            val updatedDrawingsCount = drawings.count { existingDrawingIds.contains(it.id) }

            Timber.d(
                "DrawingSyncManager: Prepared ${drawings.size} drawings ($newDrawingsCount new, $updatedDrawingsCount updates)",
            )
            Timber.d("DrawingSyncManager: Sample drawing IDs: ${drawings.take(5).map { it.id }}")

            // Download thumbnails BEFORE saving to database to prevent UI flickering
            Timber.d("DrawingSyncManager: Downloading thumbnails for remote drawings...")
            val drawingsWithThumbnails = thumbnailDownloader.downloadThumbnails(drawings)
            Timber.i("DrawingSyncManager: Thumbnail download completed")

            // Batch save all drawings to database (now with local thumbnailPath set)
            // UI loading state will only clear when thumbnails are ready
            Timber.d("DrawingSyncManager: Saving ${drawingsWithThumbnails.size} drawings to database...")
            localDrawingDataSource.saveDrawings(drawingsWithThumbnails)
            Timber.i("DrawingSyncManager: Successfully saved ${drawingsWithThumbnails.size} drawings to database!")

            // Background file downloads can be implemented later as a separate task
            // For now, we display remote thumbnails and download SVGs on-demand

            return SyncResult(
                success = true,
                newDrawingsCount = newDrawingsCount,
                updatedDrawingsCount = updatedDrawingsCount,
                failedDrawingsCount = 0,
                error = null,
            )
        } catch (e: Exception) {
            Timber.e(e, "DrawingSyncManager: Exception while syncing drawings from manifest")
            Timber.e(e, "DrawingSyncManager: Error details: ${e.message}")
            e.printStackTrace()
            return SyncResult(
                success = false,
                newDrawingsCount = 0,
                updatedDrawingsCount = 0,
                failedDrawingsCount = manifest.drawings.size,
                error = "Failed to save drawings: ${e.message}",
            )
        }
    }

    override suspend fun checkForUpdates(): UpdateCheckResult = try {
        val currentVersion = manifestDataSource.getCurrentManifestVersion()
        val manifest = manifestDataSource.fetchRemoteManifest()
        val remoteVersion = manifest.version

        UpdateCheckResult(
            updatesAvailable = remoteVersion > currentVersion,
            currentVersion = currentVersion,
            latestVersion = remoteVersion,
        )
    } catch (e: Exception) {
        UpdateCheckResult(
            updatesAvailable = false,
            currentVersion = manifestDataSource.getCurrentManifestVersion(),
            latestVersion = manifestDataSource.getCurrentManifestVersion(),
        )
    }

    override suspend fun hasSyncedToday(): Boolean {
        val lastSyncTimestamp = manifestDataSource.getLastSyncTimestamp() ?: return false

        // Get start of today in milliseconds
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        val startOfToday = calendar.timeInMillis

        return lastSyncTimestamp >= startOfToday
    }

    /**
     * Converts RemoteDrawing from manifest to Drawing entity.
     * Stores remote URLs for immediate display, local file paths are null until downloaded.
     *
     * @param remote RemoteDrawing from manifest
     * @param isNew Whether this is a new drawing (not in database)
     * @return Drawing entity with remote URLs set
     */
    private fun remoteDrawingToDrawing(remote: RemoteDrawing, isNew: Boolean): Drawing = Drawing(
        id = remote.id,
        name = remote.name,
        nameEn = remote.nameEn,
        sourceId = null, // Remote drawings don't have R.drawable resources
        category = remote.category,
        difficulty = remote.difficulty,
        tags = remote.tags,
        svgPath = null, // Will be set when SVG is downloaded
        thumbnailPath = null, // Will be set when thumbnail is downloaded
        svgUrl = remote.svgUrl, // Remote URL for lazy download
        thumbnailUrl = remote.thumbnailUrl, // Remote URL for immediate display
        aspectRatio = remote.aspectRatio,
        width = remote.dimensions.width,
        height = remote.dimensions.height,
        fileSize = remote.fileSize,
        premium = remote.premium,
        addedDate = remote.addedDate,
        checksum = remote.checksum,
        isLocal = false,
        syncStatus = SyncStatus.NOT_SYNCED, // Files not downloaded yet
    )
}
