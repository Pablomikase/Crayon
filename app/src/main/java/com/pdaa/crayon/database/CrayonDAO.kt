package com.pdaa.crayon.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pdaa.crayon.database.models.DrawingDB
import com.pdaa.crayon.database.models.PaintingDB
import kotlinx.coroutines.flow.Flow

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

}