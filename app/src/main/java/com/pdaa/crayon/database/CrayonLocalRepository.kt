package com.pdaa.crayon.database

import com.pdaa.crayon.database.models.asUIModel
import com.pdaa.crayon.ui.models.DrawingUI
import com.pdaa.crayon.ui.models.DrawingsLibrary
import com.pdaa.crayon.ui.models.PaintingUI
import com.pdaa.crayon.ui.models.asDBModel
import com.pdaa.crayon.ui.models.asUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class CrayonLocalRepository(
    private val crayonDAO: CrayonDAO
): CrayonDataSource {
    override suspend fun getAllPaintings(): Flow<List<PaintingUI>> {
        return crayonDAO.getPaintings().map { myList -> myList.map { it.asUIModel()} }
    }

    override suspend fun savePainting(painting: PaintingUI) {
        crayonDAO.savePainting(painting.asDBModel())
    }

    override suspend fun getAllDrawings(): Flow<List<DrawingUI>> = flow {
        emit(DrawingsLibrary.cataloge.map { it.asUiModel() }.apply { first().isSelected = true })
    }
}