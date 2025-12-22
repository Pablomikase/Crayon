package com.pdaa.crayon.common.utils

/**
 * Maps internal drawing names to their corresponding drawable resource names
 * Used to display animal icon thumbnails in features like paintings gallery
 * Shared utility in common module to avoid circular dependencies
 *
 * Uses string-based resource names to avoid compile-time dependencies on dashboard module
 */
object DrawingIconMapper {
    /**
     * Returns the drawable resource name for a given drawing name
     * Handles multiple variants of the same animal (e.g., "Leon" and "Leon Mirando")
     *
     * @param internalName The internal name of the drawing (e.g., "Ardilla", "Leon")
     * @return Drawable resource name (e.g., "drawing_animals_ardilla")
     */
    fun getDrawingIconName(internalName: String): String {
        return when (internalName) {
            "Ardilla" -> "drawing_animals_ardilla"
            "Buho" -> "drawing_animals_buho"
            "Elefante", "Elefantito" -> "drawing_animals_elefante"
            "Jirafa" -> "drawing_animals_jirafa"
            "Leon", "Leon Mirando" -> "drawing_animals_leon"
            "Mono" -> "drawing_animals_monoraro"
            "Oso", "Oso Feliz" -> "drawing_animals_oso"
            "Oso2" -> "drawing_animals_oso2"
            "Perro", "Perrito", "Perro peludo" -> "drawing_animals_perro"
            "Zorro", "Zorro feliz" -> "drawing_animals_zorro"
            "Pollito", "Pollito y su hijo" -> "drawing_animals_pollito"
            "koala" -> "drawing_animals_coala"
            "Gato", "Gatito" -> "drawing_animals_gato"
            "Venado", "Venado feliz" -> "drawing_animals_venado"
            else -> "drawing_animals_coala" // Fallback to koala
        }
    }

    /**
     * Returns an emoji representation for a given drawing name
     * Optional visual supplement for future enhancements
     *
     * @param internalName The internal name of the drawing
     * @return Emoji string representing the animal
     */
    fun getDrawingEmoji(internalName: String): String {
        return when (internalName) {
            "Ardilla" -> "🐿️"
            "Buho" -> "🦉"
            "Elefante", "Elefantito" -> "🐘"
            "Jirafa" -> "🦒"
            "Leon", "Leon Mirando" -> "🦁"
            "Mono" -> "🐵"
            "Oso", "Oso Feliz", "Oso2" -> "🐻"
            "Perro", "Perrito", "Perro peludo" -> "🐕"
            "Zorro", "Zorro feliz" -> "🦊"
            "Pollito", "Pollito y su hijo" -> "🐥"
            "koala" -> "🐨"
            "Gato", "Gatito" -> "🐱"
            "Venado", "Venado feliz" -> "🦌"
            else -> "🐨"
        }
    }
}
