package com.pdaa.crayon.database.repository

import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.domain.sync.data.RemoteDrawingDataSource
import com.pdaa.crayon.domain.sync.entity.SyncStatus
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingDownloadResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.MessageDigest

/**
 * Regression suite for the two bugs we hit when remote drawings sometimes
 * opened the canvas with the wrong template ("previous drawing shown") or
 * with stale bytes after a backend content swap.
 *
 * The tests focus on the manager because that's where the broken contract
 * lived — the loading screen was a faithful subscriber to a flow that was
 * leaking the wrong drawing.
 */
class DrawingDownloadManagerImplTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var remoteDataSource: RemoteDrawingDataSource
    private lateinit var localDataSource: DrawingLocalDataSource
    private lateinit var manager: DrawingDownloadManagerImpl

    @Before
    fun setUp() {
        remoteDataSource = mockk(relaxed = true)
        localDataSource = mockk(relaxed = true)
        manager = DrawingDownloadManagerImpl(remoteDataSource, localDataSource)
    }

    @After
    fun tearDown() {
        manager.resetState()
    }

    // --- Bug 1: previous drawing shown ----------------------------------

    @Test
    fun `downloadDrawingSVG returns the drawing it was called for, not whoever wrote the flow last`() = runTest {
        // Two real downloads. Result must always carry the requested drawing,
        // not whichever transition happened to land in the shared StateFlow.
        val mushroomFile = tempFolder.newFile("mushroom.svg").apply { writeText("<svg>mushroom</svg>") }
        val beeFile = tempFolder.newFile("abeja.svg").apply { writeText("<svg>bee</svg>") }
        val mushroom = remoteDrawing("nature_mushroom").copy(checksum = md5(mushroomFile))
        val bee = remoteDrawing("nature_abeja").copy(checksum = md5(beeFile))

        coEvery { remoteDataSource.downloadDrawingSVG(match { it.id == mushroom.id }) } returns
            mushroomFile.absolutePath
        coEvery { remoteDataSource.downloadDrawingSVG(match { it.id == bee.id }) } returns beeFile.absolutePath

        val mushroomResult = manager.downloadDrawingSVG(mushroom) as DrawingDownloadResult.Success
        assertEquals(mushroom.id, mushroomResult.drawing.id)

        val beeResult = manager.downloadDrawingSVG(bee) as DrawingDownloadResult.Success
        assertEquals(bee.id, beeResult.drawing.id)
    }

    @Test
    fun `parallel downloads each return their own drawing`() = runTest {
        // Mirrors the user racing back+tap on a different template before the
        // first download finishes. Each caller must observe its own success.
        val mushroomFile = tempFolder.newFile("mushroom-par.svg").apply { writeText("m") }
        val beeFile = tempFolder.newFile("bee-par.svg").apply { writeText("b") }
        val mushroom = remoteDrawing("nature_mushroom").copy(checksum = md5(mushroomFile))
        val bee = remoteDrawing("nature_abeja").copy(checksum = md5(beeFile))

        coEvery { remoteDataSource.downloadDrawingSVG(match { it.id == mushroom.id }) } returns
            mushroomFile.absolutePath
        coEvery { remoteDataSource.downloadDrawingSVG(match { it.id == bee.id }) } returns beeFile.absolutePath

        val results =
            listOf(
                async { manager.downloadDrawingSVG(mushroom) },
                async { manager.downloadDrawingSVG(bee) },
            ).awaitAll()

        val ids = results.filterIsInstance<DrawingDownloadResult.Success>().map { it.drawing.id }
        assertTrue("both calls must succeed: $results", ids.containsAll(listOf(mushroom.id, bee.id)))
    }

    @Test
    fun `download failure surfaces as Error result and does not bleed into next caller`() = runTest {
        val mushroom = remoteDrawing("nature_mushroom")
        val bee = remoteDrawing("nature_abeja")
        val beeFile = tempFolder.newFile("bee-after-error.svg").apply { writeText("bee bytes") }

        coEvery { remoteDataSource.downloadDrawingSVG(match { it.id == mushroom.id }) } throws
            RuntimeException("network unreachable")
        coEvery { remoteDataSource.downloadDrawingSVG(match { it.id == bee.id }) } returns beeFile.absolutePath

        val mushroomResult = manager.downloadDrawingSVG(mushroom)
        assertTrue("mushroom should fail", mushroomResult is DrawingDownloadResult.Error)
        assertEquals("network unreachable", (mushroomResult as DrawingDownloadResult.Error).message)

        val beeWithChecksum = bee.copy(checksum = md5(beeFile))
        val beeResult = manager.downloadDrawingSVG(beeWithChecksum) as DrawingDownloadResult.Success
        assertEquals(bee.id, beeResult.drawing.id)
    }

    @Test
    fun `Success persists the downloaded svgPath via local data source`() = runTest {
        val file = tempFolder.newFile("persist.svg").apply { writeText("svg") }
        val drawing = remoteDrawing("animals_horse").copy(checksum = md5(file))
        coEvery { remoteDataSource.downloadDrawingSVG(any()) } returns file.absolutePath

        val saved = slot<Drawing>()
        coEvery { localDataSource.saveDrawing(capture(saved)) } returns Unit

        manager.downloadDrawingSVG(drawing)

        assertEquals(file.absolutePath, saved.captured.svgPath)
        assertEquals(drawing.id, saved.captured.id)
    }

    // --- Bug 2: stale cached version --------------------------------------

    @Test
    fun `isDrawingDownloaded returns false when cached file checksum mismatches manifest`() = runTest {
        val cachedFile = tempFolder.newFile("stale-mushroom.svg").apply { writeText("old bytes") }
        val drawing =
            remoteDrawing("nature_mushroom").copy(
                svgPath = cachedFile.absolutePath,
                checksum = "expected-new-checksum-from-manifest",
            )

        val downloaded = manager.isDrawingDownloaded(drawing)

        assertFalse(
            "stale cached file must be reported as not-downloaded so the loading screen re-fetches",
            downloaded,
        )
    }

    @Test
    fun `isDrawingDownloaded returns true when cached file matches manifest checksum`() = runTest {
        val cachedFile = tempFolder.newFile("fresh-bee.svg").apply { writeText("fresh bytes") }
        val drawing =
            remoteDrawing("nature_abeja").copy(
                svgPath = cachedFile.absolutePath,
                checksum = md5(cachedFile),
            )

        assertTrue(manager.isDrawingDownloaded(drawing))
    }

    @Test
    fun `isDrawingDownloaded returns false when svgPath points at a missing file`() = runTest {
        val missing = File(tempFolder.root, "never-existed.svg")
        val drawing = remoteDrawing("nature_sunflower").copy(svgPath = missing.absolutePath)

        assertFalse(manager.isDrawingDownloaded(drawing))
    }

    @Test
    fun `isDrawingDownloaded returns false when svgPath is null`() = runTest {
        val drawing = remoteDrawing("nature_sunflower").copy(svgPath = null)
        assertFalse(manager.isDrawingDownloaded(drawing))
    }

    @Test
    fun `isDrawingDownloaded is permissive when manifest publishes no checksum`() = runTest {
        // Older drawings sometimes ship with an empty checksum. If we can't
        // compare we must trust the cache rather than re-download every open.
        val cachedFile = tempFolder.newFile("nochecksum.svg").apply { writeText("payload") }
        val drawing =
            remoteDrawing("shapes_circle").copy(
                svgPath = cachedFile.absolutePath,
                checksum = null,
            )

        assertTrue(manager.isDrawingDownloaded(drawing))
    }

    @Test
    fun `local drawings are always considered downloaded`() = runTest {
        val drawing =
            Drawing(
                id = "local_squirrel",
                name = "Ardilla",
                category = "local",
                isLocal = true,
                sourceId = 1234,
            )
        assertTrue(manager.isDrawingDownloaded(drawing))
    }

    @Test
    fun `downloadDrawingSVG short-circuits with Success when cache already matches manifest`() = runTest {
        val cachedFile = tempFolder.newFile("cached.svg").apply { writeText("matched") }
        val drawing =
            remoteDrawing("animals_horse").copy(
                svgPath = cachedFile.absolutePath,
                checksum = md5(cachedFile),
            )

        val result = manager.downloadDrawingSVG(drawing)

        assertTrue(result is DrawingDownloadResult.Success)
        coVerify(exactly = 0) { remoteDataSource.downloadDrawingSVG(any()) }
    }

    @Test
    fun `downloadDrawingSVG re-downloads when manifest checksum no longer matches cache`() = runTest {
        // Reproduces the user complaint: a mushroom whose backend bytes were
        // refreshed under the same id must not open with the stale local copy.
        val cachedFile = tempFolder.newFile("stale.svg").apply { writeText("OLD") }
        val newFile = tempFolder.newFile("fresh-from-backend.svg").apply { writeText("NEW") }
        val drawing =
            remoteDrawing("nature_mushroom").copy(
                svgPath = cachedFile.absolutePath,
                checksum = md5(newFile), // manifest already has the new checksum
            )
        coEvery { remoteDataSource.downloadDrawingSVG(any()) } returns newFile.absolutePath

        val result = manager.downloadDrawingSVG(drawing) as DrawingDownloadResult.Success

        assertEquals(newFile.absolutePath, result.drawing.svgPath)
        coVerify(exactly = 1) { remoteDataSource.downloadDrawingSVG(any()) }
    }

    // --- helpers ----------------------------------------------------------

    private fun remoteDrawing(id: String) = Drawing(
        id = id,
        name = id,
        nameEn = id,
        category = id.substringBefore('_'),
        difficulty = "easy",
        tags = emptyList(),
        svgPath = null,
        thumbnailPath = null,
        svgUrl = "https://cdn.example/$id.svg",
        thumbnailUrl = null,
        aspectRatio = "4:5",
        width = 1200,
        height = 1500,
        fileSize = 0,
        premium = false,
        addedDate = "2026-01-01",
        checksum = null,
        isLocal = false,
        syncStatus = SyncStatus.NOT_SYNCED,
    )

    private fun md5(file: File): String {
        val digest = MessageDigest.getInstance("MD5")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    @Suppress("UNUSED_PARAMETER")
    private fun assertNotNullForCompiler(value: Any?) = assertNotNull(value)
}
