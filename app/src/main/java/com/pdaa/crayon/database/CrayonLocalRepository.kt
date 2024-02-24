package com.pdaa.crayon.database

import com.pdaa.crayon.database.models.asUIModel
import com.pdaa.crayon.ui.models.PaintingUI
import com.pdaa.crayon.ui.models.asDBModel

class CrayonLocalRepository(
    private val crayonDAO: CrayonDAO
): CrayonDataSource {
    override suspend fun getAllPaintings(): List<PaintingUI> {
        return crayonDAO.getPaintings().map { it.asUIModel() }
    }

    override suspend fun savePainting(painting: PaintingUI) {
        crayonDAO.savePainting(painting.asDBModel())
    }
}