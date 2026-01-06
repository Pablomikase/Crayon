package com.pdaa.crayon.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LoadingIndicatorDefaults


import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Indicador de carga genérico usando Material 3 Expressive LoadingIndicator oficial.
 *
 * Utiliza el LoadingIndicator oficial de Material 3 Expressive con formas cambiantes (morphing polygons).
 * Diseñado para niños: 100% visual, sin texto, animación expresiva y fluida.
 *
 * **Características:**
 * - ✨ Formas cambiantes animadas (Material 3 Expressive oficial)
 * - 🎨 Color del theme (primary por defecto)
 * - 🔄 Animación fluida built-in con morphing
 * - 🌈 Soporte de Dynamic Color (Material You)
 * - 👶 100% visual, sin texto (kid-friendly)
 * - 💎 7 formas diferentes que mutan suavemente
 *
 * **Uso recomendado:**
 * - Full-screen loading: size = 80-96dp
 * - Inline loading: size = 48-64dp
 * - Thumbnail loading: size proporcional al thumbnail
 *
 * **Contextos de uso:**
 * - Carga desde servidor remoto
 * - Procesos exhaustivos
 * - Sincronización de datos
 * - Descarga de archivos
 *
 * @param modifier Modificadores de Compose
 * @param size Tamaño del indicador (default: 64dp para visibilidad óptima)
 * @param color Color del indicador (default: primary del theme)
 *
 * @sample
 * ```kotlin
 * // Uso básico
 * CrayonLoadingIndicator()
 *
 * // Con tamaño personalizado
 * CrayonLoadingIndicator(size = 96.dp)
 *
 * // Centrado en pantalla completa
 * Box(
 *     modifier = Modifier.fillMaxSize(),
 *     contentAlignment = Alignment.Center
 * ) {
 *     CrayonLoadingIndicator(size = 80.dp)
 * }
 * ```
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CrayonLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        LoadingIndicator(
            polygons = LoadingIndicatorDefaults.IndeterminateIndicatorPolygons
        )

    }
}

@Preview(showBackground = true)
@Composable
private fun CrayonLoadingIndicatorPreview() {
    MaterialTheme {
        CrayonLoadingIndicator()
    }
}

