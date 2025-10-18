package com.pdaa.crayon.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pdaa.crayon.database.models.PaintingDB
import kotlinx.coroutines.flow.Flow

@Dao
interface CrayonDAO {

    @Query("SELECT * FROM painting")
    fun getPaintings(): Flow<List<PaintingDB>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePainting(painting: PaintingDB)



}