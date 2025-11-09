package com.pdaa.crayon.data

import com.pdaa.crayon.entity.PaintingUI
import kotlinx.coroutines.flow.Flow

interface PaintingDataSource {

    fun getAllPaintings(): Flow<List<PaintingUI>>

    suspend fun getPaintingById(paintingId: String): PaintingUI?

    suspend fun savePainting(painting: PaintingUI)

    suspend fun deletePainting(paintingId: String)

    suspend fun deletePaintings(paintingIds: List<String>)

    suspend fun cleanupOldDeletedPaintings(olderThanDays: Int = 30): Int

}