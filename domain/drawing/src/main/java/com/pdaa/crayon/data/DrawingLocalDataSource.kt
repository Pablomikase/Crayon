package com.pdaa.crayon.data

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
     * Gets drawings filtered by category.
     *
     * @param category Category to filter by (e.g., "animals", "shapes")
     * @return Flow of drawings in that category
     */
    fun getDrawingsByCategory(category: String): Flow<List<DrawingUI>>
}