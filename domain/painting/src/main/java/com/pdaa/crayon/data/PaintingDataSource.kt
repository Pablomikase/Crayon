package com.pdaa.crayon.data

import com.pdaa.crayon.entity.PaintingUI
import kotlinx.coroutines.flow.Flow

interface PaintingDataSource {

    suspend fun getAllPaintings(): Flow<List<PaintingUI>>
    suspend fun savePainting(painting:PaintingUI)



}