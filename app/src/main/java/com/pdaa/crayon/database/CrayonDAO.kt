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

    @Query("SELECT * FROM painting")
    fun getPaintings(): Flow<List<PaintingDB>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePainting(painting: PaintingDB)

    @Query("SELECT * FROM drawing ORDER BY id ASC")
    fun getDrawings(): Flow<List<DrawingDB>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDrawing(drawing: DrawingDB)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDrawings(drawings: List<DrawingDB>)

}