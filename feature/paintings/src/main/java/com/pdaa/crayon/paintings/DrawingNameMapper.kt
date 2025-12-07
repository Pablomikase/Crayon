package com.pdaa.crayon.paintings

import androidx.annotation.StringRes
import com.pdaa.crayon.ui.common.R

/**
 * Maps internal drawing names (in Spanish) to localized string resource IDs
 * This allows the same internal identifier to display different names based on device language
 */
object DrawingNameMapper {
    @StringRes
    fun getDrawingNameRes(internalName: String): Int {
        return when (internalName) {
            "Ardilla" -> R.string.drawing_name_ardilla
            "Buho" -> R.string.drawing_name_buho
            "Elefante" -> R.string.drawing_name_elefante
            "Jirafa" -> R.string.drawing_name_jirafa
            "Leon" -> R.string.drawing_name_leon
            "Mono" -> R.string.drawing_name_mono
            "Oso" -> R.string.drawing_name_oso
            "Oso Feliz" -> R.string.drawing_name_oso_feliz
            "Perro" -> R.string.drawing_name_perro
            "Zorro" -> R.string.drawing_name_zorro
            "Pollito" -> R.string.drawing_name_pollito
            "koala" -> R.string.drawing_name_koala
            "Elefantito" -> R.string.drawing_name_elefantito
            "Gato" -> R.string.drawing_name_gato
            "Gatito" -> R.string.drawing_name_gatito
            "Leon Mirando" -> R.string.drawing_name_leon_mirando
            "Perrito" -> R.string.drawing_name_perrito
            "Perro peludo" -> R.string.drawing_name_perro_peludo
            "Pollito y su hijo" -> R.string.drawing_name_pollito_y_su_hijo
            "Venado" -> R.string.drawing_name_venado
            "Venado feliz" -> R.string.drawing_name_venado_feliz
            "Zorro feliz" -> R.string.drawing_name_zorro_feliz
            else -> R.string.drawing_name_koala // Default fallback
        }
    }
}
