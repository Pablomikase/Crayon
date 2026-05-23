package com.pdaa.crayon.sync.repository

import android.content.Context
import com.pdaa.crayon.domain.sync.entity.Dimensions
import com.pdaa.crayon.domain.sync.entity.RemoteDrawing
import com.pdaa.crayon.sync.download.FileDownloader
import com.pdaa.crayon.sync.storage.FileStorage
import com.pdaa.crayon.sync.validation.ChecksumValidator
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.File

/**
 * Guards the SVG download path against silent regressions of the checksum
 * mismatch incident: when the bytes the device receives don't match the
 * manifest, the file MUST be deleted and the exception MUST surface the
 * expected/actual mismatch so future investigations don't have to add
 * instrumentation again.
 */
class RemoteDrawingRepositoryImplTest {
    private lateinit var context: Context
    private lateinit var fileDownloader: FileDownloader
    private lateinit var fileStorage: FileStorage
    private lateinit var checksumValidator: ChecksumValidator
    private lateinit var repo: RemoteDrawingRepositoryImpl

    private val sampleDrawing =
        RemoteDrawing(
            id = "nature_sunflower",
            name = "Girasol",
            nameEn = "Sunflower",
            category = "nature",
            difficulty = "hard",
            tags = emptyList(),
            svgUrl = "https://example/sunflower.svg?v=5adf19c3",
            thumbnailUrl = "https://example/sunflower.webp?v=be8d4c35",
            aspectRatio = "4:5",
            dimensions = Dimensions(1200, 1500),
            fileSize = 31107,
            premium = false,
            addedDate = "2026-04-19",
            checksum = "5adf19c33eefc88dfbd9607b4c18e6f6",
        )

    @Before
    fun setUp() {
        context = mockk(relaxed = true)
        fileDownloader = mockk(relaxed = true)
        fileStorage = mockk(relaxed = true)
        checksumValidator = mockk(relaxed = true)

        repo =
            RemoteDrawingRepositoryImpl(
                context,
                fileDownloader,
                fileStorage,
                checksumValidator,
            )
    }

    @Test
    fun `successful download returns the local file path`() = runTest {
        val svgFile =
            mockk<File>(relaxed = true) {
                every { absolutePath } returns "/tmp/nature/sunflower.svg"
            }
        every { fileStorage.getDrawingFile(any(), any()) } returns svgFile
        coEvery { fileDownloader.downloadDrawing(any(), any()) } returns
            FileDownloader.DownloadResult.Success(svgFile, 31107L)
        coEvery { checksumValidator.validateFile(any(), any()) } returns
            ChecksumValidator.ValidationResult.Valid

        val path = repo.downloadDrawingSVG(sampleDrawing)

        assertNotNull(path)
        assertTrue(path.endsWith("sunflower.svg"))
        coVerify(exactly = 0) { fileStorage.deleteDrawing(any(), any()) }
    }

    @Test
    fun `checksum mismatch deletes the local file and surfaces expected vs actual`() = runTest {
        val svgFile =
            mockk<File>(relaxed = true) {
                every { absolutePath } returns "/tmp/nature/sunflower.svg"
            }
        every { fileStorage.getDrawingFile(any(), any()) } returns svgFile
        coEvery { fileDownloader.downloadDrawing(any(), any()) } returns
            FileDownloader.DownloadResult.Success(svgFile, 31107L)
        coEvery { checksumValidator.validateFile(any(), any()) } returns
            ChecksumValidator.ValidationResult.Invalid(
                expected = "5adf19c33eefc88dfbd9607b4c18e6f6",
                actual = "deadbeefdeadbeefdeadbeefdeadbeef",
            )

        try {
            repo.downloadDrawingSVG(sampleDrawing)
            fail("expected exception")
        } catch (e: Exception) {
            // The error message must carry both checksums so production logs
            // are actionable without re-instrumenting the build.
            val msg = e.message.orEmpty()
            assertTrue("expected actual checksum in error: $msg", msg.contains("deadbeef"))
            assertTrue("expected manifest checksum in error: $msg", msg.contains("5adf19c3"))
        }

        // Corrupted bytes must not stay on disk — otherwise the next sync sees
        // a phantom file and treats it as a valid cache hit. But only the SVG
        // gets deleted: a failed SVG download has no bearing on the
        // separately-downloaded thumbnail, and wiping it would make the cell
        // flicker for a problem the user can't fix.
        coVerify(exactly = 1) { fileStorage.deleteDrawingSvg("nature_sunflower", "nature") }
        coVerify(exactly = 0) { fileStorage.deleteDrawing(any(), any()) }
    }

    @Test
    fun `download failure throws without touching the checksum validator`() = runTest {
        every { fileStorage.getDrawingFile(any(), any()) } returns mockk(relaxed = true)
        coEvery { fileDownloader.downloadDrawing(any(), any()) } returns
            FileDownloader.DownloadResult.Failure("network down")

        try {
            repo.downloadDrawingSVG(sampleDrawing)
            fail("expected exception")
        } catch (e: Exception) {
            assertTrue(e.message!!.contains("network down"))
        }

        // No bytes downloaded → nothing to validate, nothing to delete.
        coVerify(exactly = 0) { checksumValidator.validateFile(any(), any()) }
    }
}
