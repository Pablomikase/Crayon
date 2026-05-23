package com.pdaa.crayon.data

import com.pdaa.crayon.domain.sync.entity.DrawingCategory
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingUI
import kotlinx.coroutines.flow.Flow

interface DrawingLocalDataSource {
    /**
     * Gets all drawings (local + remote) as a reactive Flow.
     * Emits updates whenever the database changes.
     */
    fun getAllDrawings(): Flow<List<DrawingUI>>

    /**
     * Saves a single drawing to the database.
     * Used for syncing remote drawings.
     *
     * @param drawing Drawing to save
     */
    suspend fun saveDrawing(drawing: Drawing)

    /**
     * Batch saves multiple drawings to the database.
     * Used for efficient manifest syncing (upsert operation).
     *
     * @param drawings List of drawings to save
     */
    suspend fun saveDrawings(drawings: List<Drawing>)

    /**
     * Gets all remote drawing IDs (non-blocking).
     * Used to check which drawings are already in the database.
     *
     * @return Set of drawing IDs for remote drawings (isLocal = false)
     */
    suspend fun getAllRemoteDrawingIds(): Set<String>

    /**
     * Gets the stored checksum + category for every remote drawing currently
     * in the database. Used by sync to:
     *  - detect when the backend updates a drawing's content under the same
     *    id (URL stays, bytes change) and the local cached files need to be
     *    invalidated;
     *  - resolve the category of orphan ids (drawings that disappeared from
     *    the manifest) so the on-disk files can be cleaned up too.
     */
    suspend fun getRemoteDrawingChecksums(): Map<String, RemoteDrawingChecksum>

    /**
     * Removes the remote drawings whose ids are passed in. Used by sync to
     * clean up rows for drawings the backend retired from the manifest, so
     * users don't keep seeing drawings that no longer exist server-side.
     */
    suspend fun deleteRemoteDrawings(drawingIds: List<String>)

    /**
     * Gets drawings filtered by category.
     *
     * @param category Category to filter by (e.g., "animals", "shapes")
     * @return Flow of drawings in that category
     */
    fun getDrawingsByCategory(category: String): Flow<List<DrawingUI>>

    /**
     * Saves categories to the database (upsert operation).
     * Used during manifest sync to update categories from backend.
     *
     * @param categories List of categories to save
     */
    suspend fun saveCategories(categories: List<DrawingCategory>)

    /**
     * Gets all categories as a reactive Flow.
     * Emits updates whenever categories change in the database.
     *
     * @return Flow of all categories
     */
    fun getCategories(): Flow<List<DrawingCategory>>
}
