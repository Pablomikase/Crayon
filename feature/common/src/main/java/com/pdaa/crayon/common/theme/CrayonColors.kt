package com.pdaa.crayon.common.theme

import androidx.compose.ui.graphics.Color

// Crayon-specific semantic color tokens that don't map to Material 3 roles.
// Use these instead of inline hex literals so the canonical brand palette
// stays centralized. New tokens of this kind go here, not into call sites.
//
// See docs/DESIGN_TOKENS.md and docs/BRANDING.md for the broader system.
object CrayonColors {

    // Play Mode picker gradients. Each mode owns its identity color:
    // BlankCanvas = creative purple, Templates = structured cyan,
    // Adventure = warm orange. Border reuses the gradient end stop.
    object PlayMode {
        val blankCanvasGradientStart = Color(0xFFB388FF)
        val blankCanvasGradientEnd = Color(0xFF7C4DFF)
        val blankCanvasBorder = blankCanvasGradientEnd

        val templatesGradientStart = Color(0xFF80D8FF)
        val templatesGradientEnd = Color(0xFF40C4FF)
        val templatesBorder = templatesGradientEnd

        val adventureGradientStart = Color(0xFFFFD180)
        val adventureGradientEnd = Color(0xFFFFAB40)
        val adventureBorder = adventureGradientEnd
    }

    // Dark contrast colors used when category content sits on top of a soft
    // tinted gradient derived from CustomColor1/CustomColor2 — Material's
    // onPrimaryContainer/onSecondaryContainer don't provide enough contrast
    // against those low-alpha custom-color backgrounds.
    object CategoryContrast {
        val natureDark = Color(0xFF2D4A00)
        val vehiclesDark = Color(0xFF5C1F22)
    }
}
