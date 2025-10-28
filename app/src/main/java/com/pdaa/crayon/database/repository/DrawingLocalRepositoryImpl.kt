package com.pdaa.crayon.database.repository

import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.database.CrayonDAO
import com.pdaa.crayon.database.models.asDBModel
import com.pdaa.crayon.database.models.asUIModel
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.ui.cataloge
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class DrawingLocalRepositoryImpl(
    private val crayonDAO: CrayonDAO
): DrawingLocalDataSource {
    override suspend fun getAllDrawings(): Flow<List<DrawingUI>> {
        // Initialize database with catalog if empty
        val existingDrawings = crayonDAO.getDrawings().first()
        if (existingDrawings.isEmpty()) {
            val drawingsToInsert = cataloge.map { it.asDBModel() }
            crayonDAO.saveDrawings(drawingsToInsert)
        }

        // Return drawings from database
        return crayonDAO.getDrawings().map { drawingList ->
            drawingList.mapIndexed { index, drawingDB ->
                drawingDB.asUIModel(isSelected = index == 0)
            }
        }
    }
}