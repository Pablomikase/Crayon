package com.pdaa.crayon.common.utils

import androidx.compose.ui.graphics.Color
import com.pdaa.crayon.ui.common.R

/**
 * Enum defining available color palette categories with visual identifiers
 * @param displayNameResId String resource for category name
 * @param iconEmoji Emoji for visual identification (kid-friendly)
 * @param gradientColors Colors for text gradient effect (shows category colors)
 */
enum class ColorCategory(val displayNameResId: Int, val iconEmoji: String, val gradientColors: List<Color>) {
    BASIC(
        R.string.color_category_basic,
        "🌈", // Rainbow - represents primary colors
        listOf(Color(0xFFFF0000), Color(0xFFFFFF00), Color(0xFF0000FF)), // Red, Yellow, Blue
    ),
    PASTELS(
        R.string.color_category_pastels,
        "🌸", // Flower - represents soft, delicate colors
        listOf(Color(0xFFFFC0CB), Color(0xFFD8B2FF), Color(0xFFC8F0C8)), // Pink, Lavender, Mint
    ),
    EARTH_TONES(
        R.string.color_category_earth,
        "🌱", // Sprout - represents nature, earth colors
        listOf(Color(0xFF966F56), Color(0xFFD2B48C), Color(0xFF87A922)), // Brown, Tan, Green
    ),
    BRIGHT(
        R.string.color_category_bright,
        "🌺", // Hibiscus - represents vibrant, bold colors
        listOf(Color(0xFFFF00FF), Color(0xFFFFA500), Color(0xFFFFD700)), // Magenta, Orange, Gold
    ),
    GRAYSCALE(
        R.string.color_category_grayscale,
        "⛅", // Cloudy - represents neutral shades
        listOf(Color(0xFF000000), Color(0xFF808080), Color(0xFFFFFFFF)), // Black, Gray, White
    ),
}

/**
 * Data class representing a color palette category with its colors
 */
data class ColorPaletteCategory(val category: ColorCategory, val colors: List<Color>, val isExpanded: Boolean = false)

/**
 * Object containing all color palette definitions
 * Total: 91 colors organized in 5 thematic categories
 */
object ColorPalettes {
    /**
     * BASIC: Primary colors + essential neutrals (18 colors)
     * Essential primary, secondary colors and basic neutrals
     */
    val basicColors =
        listOf(
            Color(0xFFFF0000), // Pure Red
            Color(0xFF00FF00), // Pure Green
            Color(0xFF0000FF), // Pure Blue
            Color(0xFFFFFF00), // Pure Yellow
            Color(0xFFFF00FF), // Magenta
            Color(0xFF00FFFF), // Cyan
            Color(0xFFFF8000), // Orange
            Color(0xFF8000FF), // Purple
            Color(0xFF80FF00), // Lime
            Color(0xFF00FF80), // Spring Green
            Color(0xFF0080FF), // Azure
            Color(0xFFFF0080), // Rose
            Color(0xFFFF4444), // Light Red
            Color(0xFF44FF44), // Light Green
            Color(0xFF4444FF), // Light Blue
            Color(0xFFFFFF44), // Light Yellow
            Color(0xFF000000), // Black
            Color(0xFFFFFFFF), // White
        )

    /**
     * PASTELS: Soft, light tones (20 colors)
     * Gentle, soothing colors perfect for delicate artwork
     */
    val pastelColors =
        listOf(
            Color(0xFFFFC0CB), // Pink
            Color(0xFFFFF8DC), // Cornsilk
            Color(0xFFC6D9FF), // Periwinkle
            Color(0xFFFFE0C7), // Peach
            Color(0xFFC8F0C8), // Mint
            Color(0xFFD8B2FF), // Lavender
            Color(0xFFFFB3BA), // Light Pink
            Color(0xFFFFDFBA), // Light Peach
            Color(0xFFFFFFBA), // Light Yellow
            Color(0xFFBAFFC9), // Light Mint
            Color(0xFFBAE1FF), // Baby Blue
            Color(0xFFE0BBE4), // Mauve
            Color(0xFFFFC9DE), // Cotton Candy
            Color(0xFFFFE4E1), // Misty Rose
            Color(0xFFF0FFF0), // Honeydew
            Color(0xFFFFFACD), // Lemon Chiffon
            Color(0xFFE6E6FA), // Lavender Mist
            Color(0xFFF5F5DC), // Beige
            Color(0xFFFFE4B5), // Moccasin
            Color(0xFFFFDAB9), // Peach Puff
        )

    /**
     * EARTH TONES: Natural browns, tans, greens (18 colors)
     * Warm, natural colors inspired by earth and nature
     */
    val earthToneColors =
        listOf(
            Color(0xFF966F56), // Brown
            Color(0xFFCD853F), // Peru
            Color(0xFFD2691E), // Chocolate
            Color(0xFF8B4513), // Saddle Brown
            Color(0xFFA0522D), // Sienna
            Color(0xFFDEB887), // Burlywood
            Color(0xFFD2B48C), // Tan
            Color(0xFFBC8F8F), // Rosy Brown
            Color(0xFF808000), // Olive
            Color(0xFF556B2F), // Dark Olive Green
            Color(0xFF6B8E23), // Olive Drab
            Color(0xFF337357), // Sage Green
            Color(0xFF114232), // Dark Green
            Color(0xFF87A922), // Yellow Green
            Color(0xFFDAA520), // Goldenrod
            Color(0xFFB8860B), // Dark Goldenrod
            Color(0xFF9ACD32), // Yellow Green Bright
            Color(0xFF8FBC8F), // Dark Sea Green
        )

    /**
     * BRIGHT: Vivid, saturated colors (20 colors)
     * Bold, vibrant colors for expressive artwork
     */
    val brightColors =
        listOf(
            Color(0xFF008000), // Green
            Color(0xFF800080), // Purple
            Color(0xFFFFA500), // Orange
            Color(0xFFFFD23F), // Golden Yellow
            Color(0xFFFCDC2A), // Bright Yellow
            Color(0xFFEE4266), // Red Pink
            Color(0xFFFF7ED4), // Hot Pink
            Color(0xFFFFB5DA), // Light Hot Pink
            Color(0xFF6420AA), // Deep Purple
            Color(0xFFFF1493), // Deep Pink
            Color(0xFF00CED1), // Dark Turquoise
            Color(0xFF20B2AA), // Light Sea Green
            Color(0xFF32CD32), // Lime Green
            Color(0xFFFF4500), // Orange Red
            Color(0xFFFF6347), // Tomato
            Color(0xFF00BFFF), // Deep Sky Blue
            Color(0xFF1E90FF), // Dodger Blue
            Color(0xFF9370DB), // Medium Purple
            Color(0xFFFF69B4), // Hot Pink Bright
            Color(0xFFFFD700), // Gold
        )

    /**
     * GRAYSCALE: Black, white, and grays (15 colors)
     * Full range from black to white for shading and details
     */
    val grayscaleColors =
        listOf(
            Color(0xFF000000), // Black
            Color(0xFF1A1A1A), // Almost Black
            Color(0xFF333333), // Dark Gray
            Color(0xFF4D4D4D), // Charcoal
            Color(0xFF666666), // Dim Gray
            Color(0xFF808080), // Gray
            Color(0xFF999999), // Light Gray
            Color(0xFFB3B3B3), // Silver
            Color(0xFFCCCCCC), // Light Silver
            Color(0xFFD3D3D3), // Light Gray Bright
            Color(0xFFDCDCDC), // Gainsboro
            Color(0xFFE5E5E5), // Platinum
            Color(0xFFF0F0F0), // Very Light Gray
            Color(0xFFF5F5F5), // White Smoke
            Color(0xFFFFFFFF), // White
        )

    /**
     * Get all color categories with default expansion state
     * BASIC category is expanded by default
     */
    fun getAllCategories(): List<ColorPaletteCategory> = listOf(
        ColorPaletteCategory(ColorCategory.BASIC, basicColors, isExpanded = true),
        ColorPaletteCategory(ColorCategory.PASTELS, pastelColors, isExpanded = false),
        ColorPaletteCategory(ColorCategory.EARTH_TONES, earthToneColors, isExpanded = false),
        ColorPaletteCategory(ColorCategory.BRIGHT, brightColors, isExpanded = false),
        ColorPaletteCategory(ColorCategory.GRAYSCALE, grayscaleColors, isExpanded = false),
    )
}
