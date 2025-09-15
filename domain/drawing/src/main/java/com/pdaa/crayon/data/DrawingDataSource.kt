package com.pdaa.crayon.data

import com.pdaa.crayon.entity.DrawingUI
import kotlinx.coroutines.flow.Flow

interface DrawingDataSource {

    suspend fun getAllDrawings(): Flow<List<DrawingUI>>
}