package com.pdaa.crayon.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.pdaa.crayon.database.models.CategoryDB
import com.pdaa.crayon.database.models.DrawingDB
import com.pdaa.crayon.database.models.ManifestMetadataDB
import com.pdaa.crayon.database.models.PaintingDB
import com.pdaa.crayon.database.models.UserPreferencesDB
import kotlinx.coroutines.flow.Flow

/**
 * Lightweight projection used to detect remote drawing content changes during
 * sync without fetching the full DrawingDB row. Category is included so the
 * orphan-cleanup path can also remove the on-disk files without an extra
 * query.
 */
data class DrawingIdChecksum(
    val drawingId: String,
    val checksum: String?,
    val category: String
)

@Dao
interface CrayonDAO {

    @Query("SELECT * FROM painting WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun getPaintings(): Flow<List<PaintingDB>>

    @Query("SELECT * FROM painting WHERE id = :paintingId LIMIT 1")
    suspend fun getPaintingById(paintingId: String): PaintingDB?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePainting(painting: PaintingDB)

    @Query("UPDATE painting SET isDeleted = 1, deletedAt = :timestamp WHERE id = :paintingId")
    suspend fun softDeletePainting(paintingId: String, timestamp: Long)

    @Query("DELETE FROM painting WHERE id = :paintingId")
    suspend fun hardDeletePainting(paintingId: String)

    @Query("DELETE FROM painting WHERE isDeleted = 1 AND deletedAt < :cutoffTime")
    suspend fun cleanupDeletedPaintings(cutoffTime: Long): Int

    @Query("SELECT * FROM drawing ORDER BY id ASC")
    fun getDrawings(): Flow<List<DrawingDB>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDrawing(drawing: DrawingDB)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDrawings(drawings: List<DrawingDB>)

    /**
     * Gets IDs of all remote drawings (non-blocking).
     * Used by sync to check which drawings are already in database.
     *
     * @return List of drawing IDs for remote drawings (isLocal = 0)
     */
    @Query("SELECT drawingId FROM drawing WHERE isLocal = 0")
    suspend fun getRemoteDrawingIds(): List<String>

    /**
     * Gets id+checksum pairs for all remote drawings (non-blocking).
     * Used by sync to detect content changes when the manifest publishes a
     * new checksum for an existing drawing id.
     */
    @Query("SELECT drawingId, checksum, category FROM drawing WHERE isLocal = 0")
    suspend fun getRemoteDrawingChecksums(): List<DrawingIdChecksum>

    /**
     * Batch upsert drawings using the UPSERT operation.
     * If drawing with same drawingId exists, it will be updated.
     * Otherwise, it will be inserted.
     *
     * @param drawings List of drawings to upsert
     */
    @Upsert
    suspend fun upsertDrawings(drawings: List<DrawingDB>)

    /**
     * Removes remote drawings whose id no longer appears in the manifest.
     * isLocal = 0 is guarded so a future sync bug can't accidentally wipe
     * the bundled drawings shipped with the APK.
     */
    @Query("DELETE FROM drawing WHERE isLocal = 0 AND drawingId IN (:drawingIds)")
    suspend fun deleteRemoteDrawingsByIds(drawingIds: List<String>): Int

    // Manifest Metadata queries
    @Query("SELECT * FROM manifest_metadata WHERE id = 1 LIMIT 1")
    suspend fun getManifestMetadata(): ManifestMetadataDB?

    @Upsert
    suspend fun upsertManifestMetadata(metadata: ManifestMetadataDB)

    // Category queries
    @Query("SELECT * FROM category ORDER BY categoryId ASC")
    fun getCategories(): Flow<List<CategoryDB>>

    @Upsert
    suspend fun upsertCategories(categories: List<CategoryDB>)

    @Query("DELETE FROM category")
    suspend fun deleteAllCategories()

    // User Preferences queries
    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    suspend fun getUserPreferences(): UserPreferencesDB?

    @Upsert
    suspend fun upsertUserPreferences(preferences: UserPreferencesDB)

    @Query("UPDATE user_preferences SET drawingSaveCount = drawingSaveCount + 1 WHERE id = 1")
    suspend fun incrementDrawingSaveCount()

    @Query("UPDATE user_preferences SET lastNotificationPromptSaveCount = :saveCount WHERE id = 1")
    suspend fun updateLastNotificationPromptSaveCount(saveCount: Int)

    @Query("UPDATE user_preferences SET firstLaunchCompleted = 1 WHERE id = 1")
    suspend fun markFirstLaunchCompleted()

}