package com.pdaa.crayon.database

import com.pdaa.crayon.database.models.asUIModel
import com.pdaa.crayon.ui.models.PaintingUI
import com.pdaa.crayon.ui.models.asDBModel
import kotlinx.coroutines.flow.Flow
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
}