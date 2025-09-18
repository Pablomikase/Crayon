package com.pdaa.crayon.data

import com.pdaa.crayon.entity.DrawingUI
import kotlinx.coroutines.flow.Flow

interface DrawingLocalDataSource {

    suspend fun getAllDrawings(): Flow<List<DrawingUI>>
}