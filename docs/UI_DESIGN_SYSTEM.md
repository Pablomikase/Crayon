# UI Design System

This document describes the design system used in Crayon, based on Material 3 Expressive.

## Overview

**Crayon utiliza Material 3 Expressive**, un sistema de diseño expresivo y dinámico de Google respaldado por extensa investigación de UX (46 estudios, 18,000+ participantes). Este sistema está optimizado para crear experiencias vibrantes, emotivas y delightful - perfectamente alineado con nuestra audiencia infantil.

---

## Material 3 Expressive

Material 3 Expressive es una expansión de Material Design 3 presentada en mayo de 2025, que incluye:

- **Deeper tonal palettes**: Paletas de color más profundas y ricas
- **Variable fonts**: Tipografía dinámica con ejes ajustables (peso/ancho)
- **Expressive shapes**: Formas distintivas más orgánicas y redondeadas
- **Enhanced motion**: Sistema de física con animaciones spring expresivas
- **Updated components**: Componentes con mayor personalidad visual

**Referencias oficiales:**
- [Material 3 Styles Overview](https://m3.material.io/styles)
- [Compose Material3 Releases](https://developer.android.com/jetpack/androidx/releases/compose-material3)
- [Material 3 Expressive Research](https://supercharge.design/blog/material-3-expressive)

---

## Theme Provider

**Ubicación**: `feature/common/src/main/java/com/pdaa/crayon/common/theme/Theme.kt`

```kotlin
@Composable
fun CrayonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = colorScheme,  // Light/Dark/Dynamic
        typography = Typography,     // Complete M3 Expressive scale
        shapes = Shapes,             // Centralized organic shapes
        content = content
    )
}
```

**Características:**
- Soporte para dynamic color (Material You en Android 12+)
- Esquemas light/dark completos
- Edge-to-edge con window insets
- Material3 1.5.0-alpha10 (latest con componentes Expressive)

**Implementation**: See [feature/common/README.md](../feature/common/README.md)

---

## Typography System

**Ubicación**: `feature/common/src/main/java/com/pdaa/crayon/common/theme/Type.kt`

Crayon implementa la **escala tipográfica completa** de Material 3 Expressive con 13 estilos:

| Categoría | Estilos | Tamaños | Uso |
|-----------|---------|---------|-----|
| **Display** | Large, Medium, Small | 57sp, 45sp, 36sp | Titulares grandes y expresivos |
| **Headline** | Large, Medium, Small | 32sp, 28sp, 24sp | Encabezados de secciones |
| **Title** | Large, Medium, Small | 22sp, 16sp, 14sp | Títulos de componentes |
| **Body** | Large, Medium, Small | 16sp, 14sp, 12sp | Texto de contenido |
| **Label** | Large, Medium, Small | 14sp, 12sp, 11sp | Etiquetas UI |

### Usage Examples

```kotlin
Text(
    text = "¡Bienvenido!",
    style = MaterialTheme.typography.headlineLarge
)

Text(
    text = "Descripción del dibujo",
    style = MaterialTheme.typography.bodyMedium
)
```

**Nota:** Todas las tipografías usan `FontFamily.Default`. En el futuro se puede considerar una fuente rounded (ej: Nunito, Quicksand) más amigable para niños.

---

## Shape System

**Ubicación**: `feature/common/src/main/java/com/pdaa/crayon/common/theme/Shape.kt`

Sistema centralizado de formas expresivas y redondeadas:

### Material3 Shapes Estándar

```kotlin
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),   // Elementos muy pequeños
    small = RoundedCornerShape(8.dp),        // Chips, badges
    medium = RoundedCornerShape(12.dp),      // Cards, buttons
    large = RoundedCornerShape(16.dp),       // Modals, sheets
    extraLarge = RoundedCornerShape(28.dp)   // Dialogs, heroes
)
```

### Crayon Custom Shapes

```kotlin
object CrayonShapes {
    // Canvas y elementos de dibujo
    val canvasContainer = RoundedCornerShape(16.dp)
    val toolButton = RoundedCornerShape(12.dp)
    val colorPicker = RoundedCornerShape(24.dp)

    // Gallery y paintings
    val paintingCard = RoundedCornerShape(20.dp)
    val categoryHeader = RoundedCornerShape(16.dp)

    // Feedback overlays
    val successOverlay = RoundedCornerShape(24.dp)
    val errorMessage = RoundedCornerShape(16.dp)

    // Bottom sheets
    val bottomSheet = RoundedCornerShape(
        topStart = 28.dp, topEnd = 28.dp,
        bottomStart = 0.dp, bottomEnd = 0.dp
    )
}
```

### Usage

```kotlin
// Shapes estándar de Material3
Surface(shape = MaterialTheme.shapes.medium) { /* ... */ }

// Shapes específicas de Crayon
Surface(shape = CrayonShapes.paintingCard) { /* ... */ }
```

---

## Color System

**Ubicación**: `feature/common/src/main/java/com/pdaa/crayon/common/theme/Color.kt`

### Theme Colors

**Esquema de colores** sigue Material 3 con soporte para:
- ✅ Light theme (primarios azules, secundarios dorados)
- ✅ Dark theme (primarios azul claro, secundarios amarillo)
- ✅ Dynamic color (Material You en Android 12+)

**Tokens principales:**
- `primary` / `onPrimary`: Acciones principales, selección
- `secondary` / `onSecondary`: Acciones secundarias, controles
- `tertiary` / `onTertiary`: Acentos, elementos destacados
- `error` / `onError`: Mensajes de error
- `surface` / `onSurface`: Fondos de contenedores
- `surfaceVariant`: Contenedores sutiles
- `background`: Fondo de pantalla

### Usage

```kotlin
Box(
    modifier = Modifier
        .background(MaterialTheme.colorScheme.primary)
)

Text(
    text = "Error",
    color = MaterialTheme.colorScheme.onErrorContainer
)
```

### Drawing Color Palettes

**Ubicación**: `feature/paintingcanvas/colorPalete/ColorPalette.kt`

Paletas específicas para herramientas de dibujo:

- **BASIC** (18 colores): Colores primarios y básicos
- **PASTELS** (20 colores): Tonos suaves y delicados
- **EARTH_TONES** (18 colores): Marrones y verdes naturales
- **BRIGHT** (20 colores): Colores saturados y vivos
- **GRAYSCALE** (15 colores): Espectro completo de grises

---

## Best Practices

### 1. Use Semantic Typography

```kotlin
// ❌ AVOID - Hard-coded font size
Text(text = "Título", fontSize = 24.sp)

// ✅ CORRECT - Semantic typography scale
Text(text = "Título", style = MaterialTheme.typography.headlineSmall)
```

**Por qué:** Las escalas semánticas se ajustan automáticamente si cambias el tema, mantienen consistencia visual, y facilitan accesibilidad.

### 2. Use Centralized Shapes

```kotlin
// ❌ AVOID - Inline shape duplication
Surface(shape = RoundedCornerShape(12.dp)) { /* ... */ }

// ✅ CORRECT - System shape
Surface(shape = MaterialTheme.shapes.medium) { /* ... */ }

// ✅ CORRECT - Crayon-specific shape
Surface(shape = CrayonShapes.canvasContainer) { /* ... */ }
```

**Por qué:** Centralización permite cambiar todos los radios de una vez, mantiene consistencia visual, y facilita adopción de nuevos estilos de M3 Expressive.

### 3. Use Theme Colors

```kotlin
// ❌ AVOID - Hard-coded color
Box(modifier = Modifier.background(Color.Blue))

// ✅ CORRECT - Theme color
Box(modifier = Modifier.background(MaterialTheme.colorScheme.primary))
```

**Por qué:** Los colores del tema se adaptan a light/dark mode y dynamic color automáticamente, manteniendo contraste apropiado.

### 4. Use Expressive Animations

Material 3 Expressive enfatiza animaciones **spring** para feedback playful:

```kotlin
// ✅ GOOD - Spring animation para feedback visual
val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.9f else 1f,
    animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )
)

// Ejemplo en SavePaintButton
animate(
    targetValue = targetSize,
    animationSpec = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy
    )
)
```

**Principios de motion expresivo:**
- Usar spring physics en lugar de tween para naturalidad
- DampingRatioMediumBouncy para feedback juguetón
- Duraciones cortas (300-600ms) para respuesta inmediata
- Auto-dismissal en feedback overlays (2-3 segundos)

---

## Visual Feedback Patterns for Kids

Crayon está diseñado para niños que pueden no saber leer. Todo feedback debe ser principalmente visual.

### Success Feedback Pattern

When an action succeeds (e.g., saving a drawing), use:

#### 1. Lottie Animation Overlay
- Full-screen semi-transparent overlay (30% black background)
- Centered celebration animation (300dp)
- Auto-dismisses after 2.5 seconds
- Blocks interaction during animation

#### 2. Button Animation
- Scale spring animation (MediumBouncy)
- Color transition: Gray → Action color → Success green
- Icon change on success (e.g., Save → Check)
- 360° rotation on success

**Example Implementation**: `SavePaintButton` in [feature/paintingcanvas](../feature/paintingcanvas/README.md)

### Error Feedback Pattern

When an error occurs:

#### Icon-First Message
- Large decorative icon via `StateIcon` (feature/common), never an emoji glyph
- Minimal text: "Oops!" or similar single word
- Bright error container color
- Top-center position (doesn't cover action buttons)
- Auto-dismisses after 3 seconds

**Example**: Save error in `DrawingDesk`

### Button State Patterns

Interactive buttons should show clear visual states:

| State | Visual Appearance |
|-------|------------------|
| **Default** | Gray, standard size |
| **Active/Pressed** | Slightly smaller (0.9x scale) |
| **Processing** | Orange/amber color, pulsing or rotating |
| **Success** | Green, larger (1.3x scale), checkmark icon |
| **Disabled** | Reduced opacity, no interaction |

### Animation Guidelines

- **Duration**: 2-3 seconds max for overlays, 300-600ms for button states
- **Easing**: Spring animations for playful feel (MediumBouncy damping)
- **Iteration**: Lottie animations play once, no loops
- **Auto-dismiss**: All feedback auto-dismisses, no manual close buttons
- **Interaction blocking**: Full-screen overlays prevent accidental taps

---

## Dependencies

### Material3 Version

**Ubicación**: `gradle/libs.versions.toml`

```toml
material3 = "1.5.0-alpha10"  # Soporta componentes M3 Expressive
```

**Nota:** Material 3 Expressive está en fase **alpha**. Las APIs están estabilizándose. Se recomienda actualizar a versiones beta/stable cuando estén disponibles.

### Installation

```kotlin
dependencies {
    implementation("androidx.compose.material3:material3:1.5.0-alpha10")
}
```

---

## Accessibility Considerations

### For Children Who Cannot Read

1. **Visual Hierarchy**: Use size and color to indicate importance
2. **One signal per concept**: a drawing, a short name or an action icon, never stacked on each other
3. **No emoji as interface**: use `StateIcon` for empty and error states; use `CategoryCover` for category identity
4. **Color Coding**: Use consistent colors for similar actions
5. **Animation Feedback**: Confirm actions with playful animations

### Future Improvements

- Consider adding sound effects for actions
- Explore voice feedback for accessibility
- Test with rounded, kid-friendly fonts (Nunito, Quicksand)

---

## See Also

- [feature/common/README.md](../feature/common/README.md) - Theme implementation
- [feature/paintingcanvas/README.md](../feature/paintingcanvas/README.md) - Feedback patterns in action
- [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md) - Using design system in new features