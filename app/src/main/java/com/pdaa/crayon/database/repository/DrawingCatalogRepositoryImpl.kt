package com.pdaa.crayon.database.repository

import com.pdaa.crayon.data.DrawingCatalogRepository
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.ui.dashboard.R

class DrawingCatalogRepositoryImpl : DrawingCatalogRepository {
    override fun getAllDrawings(): List<Drawing> {
        return listOf(
            // Animales
            Drawing(name = "Ardilla", sourceId = R.drawable.drawing_animals_ardilla),
            Drawing(name = "Buho", sourceId = R.drawable.drawing_animals_buho),
            Drawing(name = "Elefante", sourceId = R.drawable.drawing_animals_elefante),
            Drawing(name = "Jirafa", sourceId = R.drawable.drawing_animals_jirafa),
            Drawing(name = "Leon", sourceId = R.drawable.drawing_animals_leon),
            Drawing(name = "Mono", sourceId = R.drawable.drawing_animals_monoraro),
            Drawing(name = "Oso", sourceId = R.drawable.drawing_animals_oso),
            Drawing(name = "Oso Feliz", sourceId = R.drawable.drawing_animals_oso2),
            Drawing(name = "Perro", sourceId = R.drawable.drawing_animals_perro),
            Drawing(name = "Zorro", sourceId = R.drawable.drawing_animals_zorro),
            Drawing(name = "Pollito", sourceId = R.drawable.drawing_animals_pollito),
            Drawing(name = "koala", sourceId = R.drawable.drawing_animals_coala),
            Drawing(name = "Elefantito", sourceId = R.drawable.drawing_animals_elefante),
            Drawing(name = "Gato", sourceId = R.drawable.drawing_animals_gato),
            Drawing(name = "Gatito", sourceId = R.drawable.drawing_animals_gato2),
            Drawing(name = "Leon Mirando", sourceId = R.drawable.drawing_animals_leon2),
            Drawing(name = "Perrito", sourceId = R.drawable.drawing_animals_perro2),
            Drawing(name = "Perro peludo", sourceId = R.drawable.drawing_animals_perropeludo),
            Drawing(name = "Pollito y su hijo", sourceId = R.drawable.drawing_animals_pollito2),
            Drawing(name = "Venado", sourceId = R.drawable.drawing_animals_venado),
            Drawing(name = "Venado feliz", sourceId = R.drawable.drawing_animals_venado2),
            Drawing(name = "Zorro feliz", sourceId = R.drawable.drawing_animals_zorro),
        )
    }
}
