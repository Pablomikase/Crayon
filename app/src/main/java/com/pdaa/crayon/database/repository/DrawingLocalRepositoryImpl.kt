package com.pdaa.crayon.database.repository

import com.pdaa.crayon.data.DrawingCatalogRepository
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.database.CrayonDAO
import com.pdaa.crayon.database.models.asDBModel
import com.pdaa.crayon.database.models.asUIModel
import com.pdaa.crayon.entity.DrawingUI
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

class DrawingLocalRepositoryImpl(
    private val crayonDAO: CrayonDAO,
    private val catalogRepository: DrawingCatalogRepository
): DrawingLocalDataSource {
    override fun getAllDrawings(): Flow<List<DrawingUI>> = flow {
        // Initialize database with catalog if empty
        val existingDrawings = crayonDAO.getDrawings().first()
        if (existingDrawings.isEmpty()) {
            val catalog = catalogRepository.getAllDrawings()
            val drawingsToInsert = catalog.map { it.asDBModel() }
            crayonDAO.saveDrawings(drawingsToInsert)
        }

        // Emit drawings from database
        crayonDAO.getDrawings().collect { drawingList ->
            emit(
                drawingList.mapIndexed { index, drawingDB ->
                    drawingDB.asUIModel(isSelected = index == 0)
                }
            )
        }
    }
}