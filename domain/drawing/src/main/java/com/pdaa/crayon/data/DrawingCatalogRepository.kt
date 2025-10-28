package com.pdaa.crayon.data

import com.pdaa.crayon.entity.Drawing

interface DrawingCatalogRepository {
    fun getAllDrawings(): List<Drawing>
}
