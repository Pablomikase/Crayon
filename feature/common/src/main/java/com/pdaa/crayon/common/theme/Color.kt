package com.pdaa.crayon.common.theme

import androidx.compose.ui.graphics.Color

// Material 3 Expressive Light Theme Colors — aligned to the canonical
// Crayon brand palette (May 2026 cascade). The mapping is:
//   primary   = crayon_blue   (anchor)
//   secondary = crayon_yellow (playful accents)
//   tertiary  = crayon_red    (expressive moments)
// Containers and "on" colors are derived shades that maintain WCAG AA.

val md_theme_light_primary = Color(0xFF4F86D2)              // crayon_blue
val md_theme_light_onPrimary = Color(0xFFFFFFFF)
val md_theme_light_primaryContainer = Color(0xFFDCE9F8)     // soft blue tint
val md_theme_light_onPrimaryContainer = Color(0xFF001E3D)
val md_theme_light_secondary = Color(0xFFF4C842)            // crayon_yellow
val md_theme_light_onSecondary = Color(0xFF1A1A1A)          // ink for AA on bright yellow
val md_theme_light_secondaryContainer = Color(0xFFFFF4D1)   // soft yellow tint
val md_theme_light_onSecondaryContainer = Color(0xFF2D2200)
val md_theme_light_tertiary = Color(0xFFF46570)             // crayon_red
val md_theme_light_onTertiary = Color(0xFFFFFFFF)
val md_theme_light_tertiaryContainer = Color(0xFFFFE3E6)    // soft pink tint
val md_theme_light_onTertiaryContainer = Color(0xFF3B0008)
val md_theme_light_error = Color(0xFFDC2626)
val md_theme_light_errorContainer = Color(0xFFFFEDED)
val md_theme_light_onError = Color(0xFFFFFFFF)
val md_theme_light_onErrorContainer = Color(0xFF5F0000)
val md_theme_light_background = Color(0xFFFCFCFF)
val md_theme_light_onBackground = Color(0xFF1A1A1A)         // crayon_ink
val md_theme_light_surface = Color(0xFFFCFCFF)
val md_theme_light_onSurface = Color(0xFF1A1A1A)            // crayon_ink
val md_theme_light_surfaceVariant = Color(0xFFE7E8F0)
val md_theme_light_onSurfaceVariant = Color(0xFF44464F)
val md_theme_light_outline = Color(0xFF76777F)
val md_theme_light_inverseOnSurface = Color(0xFFF2F0F4)
val md_theme_light_inverseSurface = Color(0xFF2F3033)
val md_theme_light_inversePrimary = Color(0xFFAFC9EE)       // lightened crayon_blue
val md_theme_light_shadow = Color(0xFF000000)
val md_theme_light_surfaceTint = Color(0xFF4F86D2)          // matches primary
val md_theme_light_outlineVariant = Color(0xFFC5C6CF)
val md_theme_light_scrim = Color(0xFF000000)

// =====================================================================
// Crayon brand palette — canonical tokens
//
// Derived from the C-Stroke launcher icon (May 2026 redesign).
// Single source of truth for any brand-expressive surface: marketing
// materials, feature accents, anything that needs to "feel like Crayon".
//
// The Material 3 light theme above (md_theme_light_*) is now aligned to
// these tokens after the May 2026 cascade.
//
// Canonical spec: docs/BRANDING.md §5.1.
// =====================================================================
val crayon_blue = Color(0xFF4F86D2)
val crayon_red = Color(0xFFF46570)
val crayon_yellow = Color(0xFFF4C842)
val crayon_green = Color(0xFF5BA869)
val crayon_ink = Color(0xFF1A1A1A)

// Seed color for theme generation — matches new primary
val seed = Color(0xFF4F86D2)

// Custom accent slots — kept for feature/home category cards.
// Slot 1: nature/refresh (green). Slot 2: expressive (red — replaced
// the previous purple, which fell outside the canonical palette).
val CustomColor1 = crayon_green
val CustomColor2 = crayon_red
val light_CustomColor1 = crayon_green
val light_onCustomColor1 = Color(0xFFFFFFFF)
val light_CustomColor1Container = Color(0xFFDBEFD9)         // soft green tint
val light_onCustomColor1Container = Color(0xFF0D2912)
val light_CustomColor2 = crayon_red
val light_onCustomColor2 = Color(0xFFFFFFFF)
val light_CustomColor2Container = Color(0xFFFCDCE0)         // soft red tint
val light_onCustomColor2Container = Color(0xFF3B0008)


//Basic palette colors
val default_palette_rojo_pastel=Color(0xFFFFC0CB)
val default_palette_amarillo_pastel=Color(0xFFFFF8DC)
val default_palette_azul_pastel=Color(0xFFC6D9FF)
val default_palette_naranja_pastel=Color(0xFFFFE0C7)
val default_palette_verde_pastel=Color(0xFFC8F0C8)
val default_palette_morado_pastel=Color(0xFFD8B2FF)
val default_palette_verde_secundario=Color(0xFF008000)
val default_palette_morado_secundario=Color(0xFF800080)
val default_palette_naranja_secundario=Color(0xFFFFA500)
//Mamíferos
val default_palette_mamifero_marron = Color(0xFF966F56)
val default_palette_mamifero_gris = Color(0xFF808080)
val default_palette_mamifero_naranja = Color(0xFFFFA500)
