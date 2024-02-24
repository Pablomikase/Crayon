package com.pdaa.crayon.database

import com.pdaa.crayon.ui.models.PaintingUI

interface CrayonDataSource {

    suspend fun getAllPaintings(): List<PaintingUI>
    suspend fun savePainting(painting:PaintingUI)
}