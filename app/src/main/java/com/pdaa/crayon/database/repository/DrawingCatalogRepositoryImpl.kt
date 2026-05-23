package com.pdaa.crayon.database.repository

import com.pdaa.crayon.data.DrawingCatalogRepository
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.ui.dashboard.R

class DrawingCatalogRepositoryImpl : DrawingCatalogRepository {
    override fun getAllDrawings(): List<Drawing> = listOf(
        // Animales (all local drawings with local_ prefix)
        Drawing(
            id = "local_ardilla",
            name = "Ardilla",
            sourceId = R.drawable.drawing_animals_ardilla,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_buho",
            name = "Buho",
            sourceId = R.drawable.drawing_animals_buho,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_elefante",
            name = "Elefante",
            sourceId = R.drawable.drawing_animals_elefante,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_jirafa",
            name = "Jirafa",
            sourceId = R.drawable.drawing_animals_jirafa,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_leon",
            name = "Leon",
            sourceId = R.drawable.drawing_animals_leon,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_mono",
            name = "Mono",
            sourceId = R.drawable.drawing_animals_monoraro,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_oso",
            name = "Oso",
            sourceId = R.drawable.drawing_animals_oso,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_oso_feliz",
            name = "Oso Feliz",
            sourceId = R.drawable.drawing_animals_oso2,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_perro",
            name = "Perro",
            sourceId = R.drawable.drawing_animals_perro,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_zorro",
            name = "Zorro",
            sourceId = R.drawable.drawing_animals_zorro,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_pollito",
            name = "Pollito",
            sourceId = R.drawable.drawing_animals_pollito,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_koala",
            name = "koala",
            sourceId = R.drawable.drawing_animals_coala,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_elefantito",
            name = "Elefantito",
            sourceId = R.drawable.drawing_animals_elefante,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_gato",
            name = "Gato",
            sourceId = R.drawable.drawing_animals_gato,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_gatito",
            name = "Gatito",
            sourceId = R.drawable.drawing_animals_gato2,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_leon_mirando",
            name = "Leon Mirando",
            sourceId = R.drawable.drawing_animals_leon2,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_perrito",
            name = "Perrito",
            sourceId = R.drawable.drawing_animals_perro2,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_perro_peludo",
            name = "Perro peludo",
            sourceId = R.drawable.drawing_animals_perropeludo,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_pollito_y_su_hijo",
            name = "Pollito y su hijo",
            sourceId = R.drawable.drawing_animals_pollito2,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_venado",
            name = "Venado",
            sourceId = R.drawable.drawing_animals_venado,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_venado_feliz",
            name = "Venado feliz",
            sourceId = R.drawable.drawing_animals_venado2,
            category = "animals",
            isLocal = true,
        ),
        Drawing(
            id = "local_zorro_feliz",
            name = "Zorro feliz",
            sourceId = R.drawable.drawing_animals_zorro,
            category = "animals",
            isLocal = true,
        ),
    )
}
