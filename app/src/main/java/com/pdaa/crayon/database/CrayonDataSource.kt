package com.pdaa.crayon.database

import com.pdaa.crayon.ui.models.DrawingUI
import com.pdaa.crayon.ui.models.PaintingUI
import kotlinx.coroutines.flow.Flow

interface CrayonDataSource {

    suspend fun getAllPaintings(): Flow<List<PaintingUI>>
    suspend fun savePainting(painting:PaintingUI)

    suspend fun getAllDrawings(): Flow<List<DrawingUI>>

}