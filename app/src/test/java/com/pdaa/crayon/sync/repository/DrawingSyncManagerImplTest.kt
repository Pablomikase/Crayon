package com.pdaa.crayon.sync.repository

import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.RemoteDrawingChecksum
import com.pdaa.crayon.domain.sync.data.ManifestDataSource
import com.pdaa.crayon.domain.sync.data.RemoteDrawingDataSource
import com.pdaa.crayon.domain.sync.entity.Dimensions
import com.pdaa.crayon.domain.sync.entity.DrawingManifest
import com.pdaa.crayon.domain.sync.entity.RemoteDrawing
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.remoteconfig.RemoteConfigRepository
import com.pdaa.crayon.sync.download.ThumbnailDownloader
import com.pdaa.crayon.sync.storage.FileStorage
import com.pdaa.crayon.sync.storage.ThumbnailCacheMigration
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Locks in the sync-time invariants that protect users from the stale local
 * cache bugs we just fixed. The tests intentionally exercise the manager via
 * its public `syncDrawings` entry point so future refactors that move logic
 * around inside `syncDrawingsFromManifest` still get caught.
 */
class DrawingSyncManagerImplTest {
    private lateinit var manifestDataSource: ManifestDataSource
    private lateinit var remoteDrawingDataSource: RemoteDrawingDataSource
    private lateinit var localDrawingDataSource: DrawingLocalDataSource
    private lateinit var thumbnailDownloader: ThumbnailDownloader
    private lateinit var fileStorage: FileStorage
    private lateinit var migration: ThumbnailCacheMigration
    private lateinit var remoteConfigRepository: RemoteConfigRepository
    private lateinit var analytics: AnalyticsManager

    private lateinit var manager: DrawingSyncManagerImpl

    @Before
    fun setUp() {
        manifestDataSource = mockk(relaxed = true)
        remoteDrawingDataSource = mockk(relaxed = true)
        localDrawingDataSource = mockk(relaxed = true)
        thumbnailDownloader = mockk(relaxed = true)
        fileStorage = mockk(relaxed = true)
        migration = mockk(relaxed = true)
        remoteConfigRepository = mockk(relaxed = true)
        analytics = mockk(relaxed = true)

        // Default happy-path stubs: thumbnail downloader passes drawings
        // through untouched, and Remote Config enforces no minimum.
        coEvery { thumbnailDownloader.downloadThumbnails(any()) } answers { firstArg() }
        coEvery { remoteConfigRepository.loadMinManifestVersion() } returns 0L
        every { migration.isPending() } returns false

        manager =
            DrawingSyncManagerImpl(
                manifestDataSource,
                remoteDrawingDataSource,
                localDrawingDataSource,
                thumbnailDownloader,
                fileStorage,
                migration,
                remoteConfigRepository,
                analytics,
            )
    }

    @Test
    fun `purges local files only for drawings whose checksum changed in the manifest`() = runTest {
        val unchanged = remoteDrawing(id = "animals_horse", category = "animals", checksum = "AAAA")
        val changed = remoteDrawing(id = "nature_sunflower", category = "nature", checksum = "NEW_CHECKSUM")
        val brandNew = remoteDrawing(id = "shapes_circle", category = "shapes", checksum = "ZZZZ")

        coEvery { manifestDataSource.fetchRemoteManifest() } returns
            DrawingManifest(
                version = 20,
                lastUpdated = "now",
                minAppVersion = "1.0.0",
                categories = emptyList(),
                drawings = listOf(unchanged, changed, brandNew),
            )
        coEvery { manifestDataSource.getCurrentManifestVersion() } returns 19
        coEvery { localDrawingDataSource.getRemoteDrawingChecksums() } returns
            mapOf(
                "animals_horse" to RemoteDrawingChecksum(checksum = "AAAA", category = "animals"),
                "nature_sunflower" to RemoteDrawingChecksum(checksum = "OLD_CHECKSUM", category = "nature"),
                // shapes_circle is missing — brand new, never had local files
            )

        manager.syncDrawings(forceSync = false)

        // The changed drawing's local files get wiped so ThumbnailDownloader
        // re-fetches the new bytes instead of reusing stale ones.
        coVerify(exactly = 1) { fileStorage.deleteDrawing("nature_sunflower", "nature") }
        // The unchanged one keeps its cached files: no wasted bandwidth.
        coVerify(exactly = 0) { fileStorage.deleteDrawing("animals_horse", any()) }
        // Brand-new drawings have no cache to invalidate.
        coVerify(exactly = 0) { fileStorage.deleteDrawing("shapes_circle", any()) }
    }

    @Test
    fun `drawings missing from the manifest are removed from DB and disk`() = runTest {
        val survivor = remoteDrawing(id = "animals_horse", category = "animals", checksum = "AAAA")
        // nature_retired is in DB but NOT in the new manifest — it must be evicted.

        coEvery { manifestDataSource.fetchRemoteManifest() } returns
            DrawingManifest(
                version = 21,
                lastUpdated = "now",
                minAppVersion = "1.0.0",
                categories = emptyList(),
                drawings = listOf(survivor),
            )
        coEvery { manifestDataSource.getCurrentManifestVersion() } returns 20
        coEvery { localDrawingDataSource.getRemoteDrawingChecksums() } returns
            mapOf(
                "animals_horse" to RemoteDrawingChecksum(checksum = "AAAA", category = "animals"),
                "nature_retired" to RemoteDrawingChecksum(checksum = "RRRR", category = "nature"),
            )

        manager.syncDrawings(forceSync = false)

        // Both file types of the retired drawing get wiped from disk, and
        // the row is removed from the DB so the cell stops appearing.
        coVerify(exactly = 1) { fileStorage.deleteDrawing("nature_retired", "nature") }
        coVerify(exactly = 1) { localDrawingDataSource.deleteRemoteDrawings(listOf("nature_retired")) }
        // Survivor is untouched.
        coVerify(exactly = 0) { fileStorage.deleteDrawing("animals_horse", any()) }
    }

    @Test
    fun `migration pending forces sync even when manifest version matches`() = runTest {
        // The user's DB is already on the latest manifest version, so the
        // normal "no update needed" short-circuit would skip the work. The
        // pending migration must override that, otherwise stuck users never
        // recover until the backend ships a new version.
        every { migration.isPending() } returns true

        coEvery { manifestDataSource.fetchRemoteManifest() } returns
            DrawingManifest(
                version = 19,
                lastUpdated = "now",
                minAppVersion = "1.0.0",
                categories = emptyList(),
                drawings = listOf(remoteDrawing(id = "animals_horse", category = "animals", checksum = "AAAA")),
            )
        coEvery { manifestDataSource.getCurrentManifestVersion() } returns 19
        coEvery { localDrawingDataSource.getRemoteDrawingChecksums() } returns emptyMap()

        val savedDrawings = slot<List<Drawing>>()
        coEvery { localDrawingDataSource.saveDrawings(capture(savedDrawings)) } answers { /* no-op */ }

        manager.syncDrawings(forceSync = false)

        // Purge ran as part of the migration handshake.
        verify(exactly = 1) { migration.purge() }
        // Sync didn't bail out at the version check — it actually called the
        // thumbnail downloader and persisted drawings.
        coVerify(exactly = 1) { thumbnailDownloader.downloadThumbnails(any()) }
        coVerify(exactly = 1) { localDrawingDataSource.saveDrawings(any()) }
        // And on a successful run, the migration flag gets committed so we
        // don't re-purge on every subsequent launch.
        verify(exactly = 1) { migration.markComplete() }
        assertEquals(1, savedDrawings.captured.size)
    }

    @Test
    fun `no migration and same version skips work entirely`() = runTest {
        // Belt-and-braces: when nothing is pending, sync stays cheap. This
        // protects the cold-launch path from accidentally re-downloading
        // every thumbnail on every app open.
        every { migration.isPending() } returns false

        coEvery { manifestDataSource.fetchRemoteManifest() } returns
            DrawingManifest(
                version = 19,
                lastUpdated = "now",
                minAppVersion = "1.0.0",
                categories = emptyList(),
                drawings = listOf(remoteDrawing(id = "animals_horse", category = "animals", checksum = "AAAA")),
            )
        coEvery { manifestDataSource.getCurrentManifestVersion() } returns 19

        val result = manager.syncDrawings(forceSync = false)

        assertTrue("sync reports success even on no-op", result.success)
        coVerify(exactly = 0) { thumbnailDownloader.downloadThumbnails(any()) }
        coVerify(exactly = 0) { localDrawingDataSource.saveDrawings(any()) }
        coVerify(exactly = 0) { fileStorage.deleteDrawing(any(), any()) }
        verify(exactly = 0) { migration.purge() }
        verify(exactly = 0) { migration.markComplete() }
    }

    @Test
    fun `remote config min manifest version forces sync even when manifest version matches`() = runTest {
        // Backend hasn't advanced the manifest number (remote 21 == local 21),
        // so the normal short-circuit would skip work. Remote Config demands a
        // higher minimum (22), which must force the sync through as a recovery
        // lever — and emit the analytics event so we can see it firing.
        coEvery { remoteConfigRepository.loadMinManifestVersion() } returns 22L

        coEvery { manifestDataSource.fetchRemoteManifest() } returns
            DrawingManifest(
                version = 21,
                lastUpdated = "now",
                minAppVersion = "1.0.0",
                categories = emptyList(),
                drawings = listOf(remoteDrawing(id = "food_apple", category = "food", checksum = "AAAA")),
            )
        coEvery { manifestDataSource.getCurrentManifestVersion() } returns 21
        coEvery { localDrawingDataSource.getRemoteDrawingChecksums() } returns emptyMap()

        val result = manager.syncDrawings(forceSync = false)

        assertTrue("sync proceeds because of the Remote Config minimum", result.success)
        coVerify(exactly = 1) { thumbnailDownloader.downloadThumbnails(any()) }
        coVerify(exactly = 1) { localDrawingDataSource.saveDrawings(any()) }
        verify(exactly = 1) { analytics.logSyncTriggered("remote_config_min_manifest") }
    }

    @Test
    fun `remote config minimum already satisfied keeps sync cheap`() = runTest {
        // Local is at or above the Remote Config minimum and the manifest number
        // hasn't moved, so the gate must NOT force any work.
        coEvery { remoteConfigRepository.loadMinManifestVersion() } returns 21L

        coEvery { manifestDataSource.fetchRemoteManifest() } returns
            DrawingManifest(
                version = 21,
                lastUpdated = "now",
                minAppVersion = "1.0.0",
                categories = emptyList(),
                drawings = listOf(remoteDrawing(id = "food_apple", category = "food", checksum = "AAAA")),
            )
        coEvery { manifestDataSource.getCurrentManifestVersion() } returns 21

        val result = manager.syncDrawings(forceSync = false)

        assertTrue("no-op sync still reports success", result.success)
        coVerify(exactly = 0) { thumbnailDownloader.downloadThumbnails(any()) }
        coVerify(exactly = 0) { localDrawingDataSource.saveDrawings(any()) }
        verify(exactly = 0) { analytics.logSyncTriggered(any()) }
    }

    @Test
    fun `a sync that died mid-flight does not block the next sync`() = runTest {
        // Regression for the stuck-sync bug: a previous run was killed during
        // thumbnail download (here: it throws). With the old DB-backed
        // `syncInProgress` flag this left the flag stuck at true and every
        // future sync aborted. Now there is no persisted gate, so the second
        // call must run to completion and persist drawings.
        coEvery { manifestDataSource.fetchRemoteManifest() } returns
            DrawingManifest(
                version = 22,
                lastUpdated = "now",
                minAppVersion = "1.0.0",
                categories = emptyList(),
                drawings = listOf(remoteDrawing(id = "food_apple", category = "food", checksum = "AAAA")),
            )
        coEvery { manifestDataSource.getCurrentManifestVersion() } returns 21
        coEvery { localDrawingDataSource.getRemoteDrawingChecksums() } returns emptyMap()

        // First sync blows up mid-download (simulates the process dying).
        coEvery { thumbnailDownloader.downloadThumbnails(any()) } throws RuntimeException("killed")
        val first = manager.syncDrawings(forceSync = false)
        assertTrue("first sync reports failure", !first.success)

        // Second sync: download now works. It must NOT be blocked by leftover state.
        coEvery { thumbnailDownloader.downloadThumbnails(any()) } answers { firstArg() }
        val second = manager.syncDrawings(forceSync = false)

        assertTrue("second sync succeeds despite the earlier crash", second.success)
        coVerify(exactly = 1) { localDrawingDataSource.saveDrawings(any()) }
    }

    @Test
    fun `failed sync does not mark migration complete`() = runTest {
        // If thumbnail downloading blows up halfway, the migration flag must
        // stay pending so the next launch retries. Otherwise a single network
        // hiccup during the rescue would strand users in the broken state
        // forever.
        every { migration.isPending() } returns true

        coEvery { manifestDataSource.fetchRemoteManifest() } returns
            DrawingManifest(
                version = 19,
                lastUpdated = "now",
                minAppVersion = "1.0.0",
                categories = emptyList(),
                drawings = listOf(remoteDrawing(id = "animals_horse", category = "animals", checksum = "AAAA")),
            )
        coEvery { manifestDataSource.getCurrentManifestVersion() } returns 19
        coEvery { localDrawingDataSource.getRemoteDrawingChecksums() } returns emptyMap()
        coEvery { thumbnailDownloader.downloadThumbnails(any()) } throws RuntimeException("boom")

        manager.syncDrawings(forceSync = false)

        verify(exactly = 1) { migration.purge() } // already attempted
        verify(exactly = 0) { migration.markComplete() } // but not committed — retry next launch
    }

    private fun remoteDrawing(id: String, category: String, checksum: String): RemoteDrawing = RemoteDrawing(
        id = id,
        name = id,
        nameEn = id,
        category = category,
        difficulty = "easy",
        tags = emptyList(),
        svgUrl = "https://example/$id.svg?v=${checksum.take(8)}",
        thumbnailUrl = "https://example/$id.webp?v=${checksum.take(8)}",
        aspectRatio = "4:5",
        dimensions = Dimensions(1200, 1500),
        fileSize = 1234,
        premium = false,
        addedDate = "2026-01-01",
        checksum = checksum,
    )
}
