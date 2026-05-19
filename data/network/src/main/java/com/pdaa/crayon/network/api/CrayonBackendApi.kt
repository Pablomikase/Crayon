package com.pdaa.crayon.network.api

import com.pdaa.crayon.network.dto.ManifestDTO
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Streaming
import retrofit2.http.Url

/**
 * Retrofit service interface for Crayon backend API.
 * Base URL: https://crayon-3a0e7.web.app
 */
interface CrayonBackendApi {

    /**
     * Fetches the current manifest with all available drawings.
     * Endpoint: GET /manifest.json
     *
     * @return ManifestDTO containing version and categorized drawings
     */
    @GET("manifest.json")
    suspend fun getManifest(): ManifestDTO

    /**
     * Downloads a drawing SVG file from the given URL.
     * Uses streaming to handle large files efficiently.
     *
     * @param url Full URL to the SVG file (e.g., "https://crayon-3a0e7.web.app/drawings/animals/horse.svg")
     * @return ResponseBody with SVG file content
     */
    @Streaming
    @GET
    suspend fun downloadDrawing(@Url url: String): Response<ResponseBody>

    /**
     * Downloads a thumbnail image from the given URL.
     * Uses streaming to handle image files efficiently.
     *
     * @param url Full URL to the thumbnail (e.g., "https://crayon-3a0e7.web.app/thumbnails/animals/horse.png")
     * @return Retrofit Response wrapping the image bytes so callers can inspect CDN cache headers
     */
    @Streaming
    @GET
    suspend fun downloadThumbnail(@Url url: String): Response<ResponseBody>
}
