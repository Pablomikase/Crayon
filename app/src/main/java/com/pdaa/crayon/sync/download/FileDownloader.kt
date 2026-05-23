package com.pdaa.crayon.sync.download

import com.pdaa.crayon.network.api.CrayonBackendApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import retrofit2.Response
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

/**
 * Handles streaming file downloads from the Crayon backend.
 * Uses OkHttp streaming to efficiently download large files without loading
 * them entirely into memory.
 */
class FileDownloader(private val api: CrayonBackendApi) {
    /**
     * Result of a file download operation.
     */
    sealed class DownloadResult {
        data class Success(val file: File, val bytesDownloaded: Long) : DownloadResult()

        data class Failure(val error: String, val exception: Exception? = null) : DownloadResult()
    }

    /**
     * Downloads a drawing SVG file from the given URL and saves it to the destination.
     * Uses streaming to handle large files efficiently.
     *
     * @param url Full URL to the SVG file
     * @param destination Local file where the content will be saved
     * @return DownloadResult indicating success or failure
     */
    suspend fun downloadDrawing(url: String, destination: File): DownloadResult {
        return withContext(Dispatchers.IO) {
            try {
                // Ensure parent directory exists
                destination.parentFile?.mkdirs()

                // Download with streaming
                val response = api.downloadDrawing(url)
                logCdnHeaders("drawing", url, response)

                val body =
                    response.body()
                        ?: return@withContext DownloadResult.Failure(
                            error = "Empty body for drawing $url (HTTP ${response.code()})",
                        )

                writeResponseBodyToDisk(body, destination)

                DownloadResult.Success(destination, destination.length())
            } catch (e: Exception) {
                // Clean up partial download
                if (destination.exists()) {
                    destination.delete()
                }
                DownloadResult.Failure(
                    error = "Failed to download drawing from $url: ${e.message}",
                    exception = e,
                )
            }
        }
    }

    /**
     * Downloads a thumbnail image from the given URL and saves it to the destination.
     * Uses streaming to handle image files efficiently.
     *
     * @param url Full URL to the thumbnail image
     * @param destination Local file where the content will be saved
     * @return DownloadResult indicating success or failure
     */
    suspend fun downloadThumbnail(url: String, destination: File): DownloadResult {
        return withContext(Dispatchers.IO) {
            try {
                // Ensure parent directory exists
                destination.parentFile?.mkdirs()

                // Download with streaming
                val response = api.downloadThumbnail(url)
                logCdnHeaders("thumbnail", url, response)

                val body =
                    response.body()
                        ?: return@withContext DownloadResult.Failure(
                            error = "Empty body for thumbnail $url (HTTP ${response.code()})",
                        )

                writeResponseBodyToDisk(body, destination)

                DownloadResult.Success(destination, destination.length())
            } catch (e: Exception) {
                // Clean up partial download
                if (destination.exists()) {
                    destination.delete()
                }
                DownloadResult.Failure(
                    error = "Failed to download thumbnail from $url: ${e.message}",
                    exception = e,
                )
            }
        }
    }

    /**
     * Logs the CDN response headers we care about for cache diagnostics.
     * x-cache + x-cache-hits tell us if Fastly's edge served bytes from its
     * cache (vs. fetching origin), which is the prime suspect when the client
     * downloads bytes whose MD5 doesn't match the freshly-published manifest.
     */
    private fun logCdnHeaders(kind: String, url: String, response: Response<ResponseBody>) {
        if (!response.isSuccessful) {
            Timber.w("FileDownloader: %s download HTTP %d for %s", kind, response.code(), url)
            return
        }
        val headers = response.headers()
        Timber.d(
            "FileDownloader: %s %s — x-cache=%s x-cache-hits=%s etag=%s last-modified=%s age=%s cc=%s",
            kind,
            url,
            headers["x-cache"] ?: "-",
            headers["x-cache-hits"] ?: "-",
            headers["etag"] ?: "-",
            headers["last-modified"] ?: "-",
            headers["age"] ?: "-",
            headers["cache-control"] ?: "-",
        )
    }

    /**
     * Writes the ResponseBody content to a file on disk using buffered streaming.
     * This prevents loading the entire file into memory.
     *
     * @param body ResponseBody from Retrofit
     * @param destination Destination file
     * @throws Exception if writing fails
     */
    private fun writeResponseBodyToDisk(body: ResponseBody, destination: File) {
        var inputStream: InputStream? = null
        var outputStream: FileOutputStream? = null

        try {
            val buffer = ByteArray(4096) // 4KB buffer
            var bytesRead: Int

            inputStream = body.byteStream()
            outputStream = FileOutputStream(destination)

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
            }

            outputStream.flush()
        } finally {
            inputStream?.close()
            outputStream?.close()
        }
    }
}
