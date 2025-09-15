package com.pdaa.crayon.database.repository

import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.database.CrayonDAO
import com.pdaa.crayon.database.models.asDBModel
import com.pdaa.crayon.database.models.asUIModel
import com.pdaa.crayon.entity.PaintingUI
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class PaintingLocalRepository(
    private val crayonDAO: CrayonDAO
): PaintingDataSource {
    override suspend fun getAllPaintings(): Flow<List<PaintingUI>> {
        return crayonDAO.getPaintings().map { myList -> myList.map { it.asUIModel()} }
    }

    override suspend fun savePainting(painting: PaintingUI) {
        crayonDAO.savePainting(painting.asDBModel())
    }


}