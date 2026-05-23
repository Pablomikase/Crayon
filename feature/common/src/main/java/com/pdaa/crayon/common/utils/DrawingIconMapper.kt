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
     * Now supports both local and remote drawing names with case-insensitive matching
     *
     * @param internalName The internal name of the drawing (e.g., "Ardilla", "Leon", "Caballo")
     * @return Drawable resource name (e.g., "drawing_animals_ardilla")
     */
    fun getDrawingIconName(internalName: String): String {
        // Normalize name: trim and convert to lowercase for matching
        val normalized = internalName.trim().lowercase()

        // Extract base animal name (remove descriptive words like "feliz", "mirando", etc.)
        val baseName = extractBaseName(normalized)

        return when (baseName) {
            "ardilla" -> "drawing_animals_ardilla"
            "buho", "búho" -> "drawing_animals_buho"
            "elefante", "elefantito" -> "drawing_animals_elefante"
            "jirafa" -> "drawing_animals_jirafa"
            "leon", "león" -> "drawing_animals_leon"
            "mono" -> "drawing_animals_monoraro"
            "oso" -> "drawing_animals_oso"
            "perro", "perrito" -> "drawing_animals_perro"
            "zorro" -> "drawing_animals_zorro"
            "pollito", "pollo" -> "drawing_animals_pollito"
            "koala", "coala" -> "drawing_animals_coala"
            "gato", "gatito" -> "drawing_animals_gato"
            "venado", "ciervo" -> "drawing_animals_venado"
            // Additional remote drawing names
            "caballo" -> "drawing_animals_leon" // Temporal mapping until caballo icon exists
            "panda" -> "drawing_animals_oso"
            "conejo" -> "drawing_animals_ardilla"
            "oveja" -> "drawing_animals_oso"
            "vaca", "toro" -> "drawing_animals_venado"
            "cerdo", "puerco", "chancho" -> "drawing_animals_cerdo"
            "gallina", "gallo" -> "drawing_animals_pollito"
            "pato" -> "drawing_animals_pollito"
            "tortuga" -> "drawing_animals_tortuga"
            "rana" -> "drawing_animals_rana"
            "pez" -> "drawing_animals_pez"
            "delfin", "delfín" -> "drawing_animals_delfin"
            "tiburon", "tiburón" -> "drawing_animals_tiburon"
            "ballena" -> "drawing_animals_ballena"
            "pulpo" -> "drawing_animals_pulpo"
            "cangrejo" -> "drawing_animals_cangrejo"
            "mariposa" -> "drawing_animals_mariposa"
            "abeja" -> "drawing_animals_abeja"
            "mariquita", "catarina" -> "drawing_animals_mariquita"
            "caracol" -> "drawing_animals_caracol"
            "serpiente", "culebra", "vibora", "víbora" -> "drawing_animals_serpiente"
            "cocodrilo", "caiman", "caimán" -> "drawing_animals_cocodrilo"
            "dinosaurio", "t-rex", "trex" -> "drawing_animals_dinosaurio"
            "dragon", "dragón" -> "drawing_animals_dragon"
            else -> "drawing_animals_coala" // Fallback to koala
        }
    }

    /**
     * Extracts the base animal name by removing common descriptive words
     * Examples: "leon mirando" -> "leon", "oso feliz" -> "oso"
     */
    private fun extractBaseName(normalizedName: String): String {
        // List of descriptive words to remove
        val descriptiveWords =
            listOf(
                "feliz",
                "triste",
                "enojado",
                "contento",
                "mirando",
                "saltando",
                "corriendo",
                "volando",
                "pequeño",
                "pequeña",
                "grande",
                "bebé",
                "bebe",
                "y",
                "su",
                "hijo",
                "peludo",
                "con",
            )

        // Split by spaces and filter out descriptive words
        val words =
            normalizedName
                .split(" ", "-", "_")
                .filter { it.isNotBlank() }
                .filterNot { it in descriptiveWords }

        // Return the first meaningful word (the animal name)
        return words.firstOrNull() ?: normalizedName
    }

    /**
     * Returns an emoji representation for a given drawing name
     * Optional visual supplement for future enhancements
     * Now supports case-insensitive matching for remote drawings
     *
     * @param internalName The internal name of the drawing
     * @return Emoji string representing the animal
     */
    fun getDrawingEmoji(internalName: String): String {
        val baseName = extractBaseName(internalName.trim().lowercase())

        return when (baseName) {
            "ardilla" -> "🐿️"
            "buho", "búho" -> "🦉"
            "elefante", "elefantito" -> "🐘"
            "jirafa" -> "🦒"
            "leon", "león" -> "🦁"
            "mono" -> "🐵"
            "oso" -> "🐻"
            "perro", "perrito" -> "🐕"
            "zorro" -> "🦊"
            "pollito", "pollo" -> "🐥"
            "koala", "coala" -> "🐨"
            "gato", "gatito" -> "🐱"
            "venado", "ciervo" -> "🦌"
            "caballo" -> "🐴"
            "panda" -> "🐼"
            "conejo" -> "🐰"
            "oveja" -> "🐑"
            "vaca", "toro" -> "🐄"
            "cerdo", "puerco", "chancho" -> "🐷"
            "gallina", "gallo" -> "🐔"
            "pato" -> "🦆"
            "tortuga" -> "🐢"
            "rana" -> "🐸"
            "pez" -> "🐟"
            "delfin", "delfín" -> "🐬"
            "tiburon", "tiburón" -> "🦈"
            "ballena" -> "🐋"
            "pulpo" -> "🐙"
            "cangrejo" -> "🦀"
            "mariposa" -> "🦋"
            "abeja" -> "🐝"
            "mariquita", "catarina" -> "🐞"
            "caracol" -> "🐌"
            "serpiente", "culebra", "vibora", "víbora" -> "🐍"
            "cocodrilo", "caiman", "caimán" -> "🐊"
            "dinosaurio", "t-rex", "trex" -> "🦕"
            "dragon", "dragón" -> "🐉"
            else -> "🐨"
        }
    }
}
