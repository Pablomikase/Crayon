package com.pdaa.crayon.database.repository

import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.database.CrayonDAO
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.entity.asUiModel
import com.pdaa.crayon.ui.cataloge
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class DrawingLocalRepositoryImpl(
    private val crayonDAO: CrayonDAO
): DrawingLocalDataSource {
    override suspend fun getAllDrawings(): Flow<List<DrawingUI>> = flow {
        val drawings = cataloge.mapIndexed { index, drawing ->
            drawing.asUiModel().copy(isSelected = index == 0)
        }
        emit(drawings)
    }
}