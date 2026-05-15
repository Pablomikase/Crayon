# Design Tokens

> Referencia técnica canónica de los tokens visuales de Crayon. Mapea
> nombres semánticos a valores exactos extraídos del código. Es el
> **contrato** entre diseño (Figma, marketing, screenshots) e implementación
> (Compose theme).
>
> **Última actualización**: 2026-05-09 · **Fuente de verdad**:
> [feature/common/.../theme/](../feature/common/src/main/java/com/pdaa/crayon/common/theme/)

---

## Cómo leer este documento

- **BRANDING.md** dice *qué significa* la marca (filosofía, voz, anti-patrones).
- **DESIGN_TOKENS.md** (este doc) dice *qué valores exactos* usa la marca.
- **UI_DESIGN_SYSTEM.md** dice *cómo aplicar* esos valores en Compose.

Si rediseñas un asset de marketing, paleta, o exportas a Figma, **este es
el doc de referencia**. Cualquier valor en otro doc debe coincidir con
estos — si no, **este gana** y el otro doc se actualiza.

---

## 1. Convenciones

### 1.1 Tipos de token

- **Primitivo** (`primitive`): valor crudo sin contexto. Ej: `#4F86D2`,
  `16.dp`, `Fredoka Bold`.
- **Semántico** (`semantic`): rol funcional que apunta a un primitivo.
  Ej: `colorScheme.primary`, `shapes.medium`, `typography.headlineLarge`.

> **Regla de oro**: el código consume tokens semánticos. Los primitivos
> solo viven en `Color.kt` / `Type.kt` / `Shape.kt`. Si un Composable
> referencia un primitivo (`Color(0xFFE91E63)`) directamente, es un bug
> de tokenización.

### 1.2 Naming

| Aspecto | Convención |
|---------|-----------|
| Color primitivo | `md_theme_<scheme>_<role>` o `light_<custom>` |
| Color semántico | `MaterialTheme.colorScheme.<role>` |
| Tipografía | `MaterialTheme.typography.<role>` (escala M3) |
| Forma estándar | `MaterialTheme.shapes.<size>` |
| Forma custom Crayon | `CrayonShapes.<context>` |

Roles de color siguen Material 3: `primary`, `onPrimary`, `primaryContainer`,
`onPrimaryContainer`, `secondary`, etc.

### 1.3 Plataforma

| Plataforma | Unidad |
|------------|--------|
| Compose color | `Color(0xFFRRGGBB)` |
| Compose dimension | `Dp` (densidad-independiente) |
| Compose tipografía | `Sp` (escala-independiente) |
| Marketing / Figma | hex (`#RRGGBB`) y px |

---

## 2. Color tokens

**Fuente**: [Color.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Color.kt)
· **Composición en**: [Theme.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Theme.kt)

### 2.1 Primitivos — Light theme

Material You (dynamic color) puede sobrescribir estos en Android 12+. La
paleta canónica de marca es siempre la light. **No existe dark theme
implementado** — todos los slots `dark_*` están sin definir.

Valores tras la cascada Fase 4 (mayo 2026) — alineados a la paleta
canónica del icono C-Stroke.

| Variable | Hex | Notas |
|----------|-----|-------|
| `md_theme_light_primary` | `#4F86D2` | `crayon_blue`. Ancla de marca |
| `md_theme_light_onPrimary` | `#FFFFFF` | |
| `md_theme_light_primaryContainer` | `#DCE9F8` | Soft blue tint derivado |
| `md_theme_light_onPrimaryContainer` | `#001E3D` | |
| `md_theme_light_secondary` | `#F4C842` | `crayon_yellow`. Acentos juguetones |
| `md_theme_light_onSecondary` | `#1A1A1A` | `crayon_ink` para AA sobre amarillo brillante |
| `md_theme_light_secondaryContainer` | `#FFF4D1` | Soft yellow tint |
| `md_theme_light_onSecondaryContainer` | `#2D2200` | |
| `md_theme_light_tertiary` | `#F46570` | `crayon_red`. Momentos celebratorios |
| `md_theme_light_onTertiary` | `#FFFFFF` | |
| `md_theme_light_tertiaryContainer` | `#FFE3E6` | Soft pink tint |
| `md_theme_light_onTertiaryContainer` | `#3B0008` | |
| `md_theme_light_error` | `#DC2626` | Solo errores reales |
| `md_theme_light_errorContainer` | `#FFEDED` | |
| `md_theme_light_onError` | `#FFFFFF` | |
| `md_theme_light_onErrorContainer` | `#5F0000` | |
| `md_theme_light_background` | `#FCFCFF` | |
| `md_theme_light_onBackground` | `#1A1A1A` | `crayon_ink` |
| `md_theme_light_surface` | `#FCFCFF` | |
| `md_theme_light_onSurface` | `#1A1A1A` | `crayon_ink` |
| `md_theme_light_surfaceVariant` | `#E7E8F0` | |
| `md_theme_light_onSurfaceVariant` | `#44464F` | |
| `md_theme_light_outline` | `#76777F` | |
| `md_theme_light_inverseOnSurface` | `#F2F0F4` | |
| `md_theme_light_inverseSurface` | `#2F3033` | |
| `md_theme_light_inversePrimary` | `#AFC9EE` | Lightened `crayon_blue` |
| `md_theme_light_shadow` | `#000000` | |
| `md_theme_light_surfaceTint` | `#4F86D2` | Coincide con primary |
| `md_theme_light_outlineVariant` | `#C5C6CF` | |
| `md_theme_light_scrim` | `#000000` | |
| `seed` | `#4F86D2` | Coincide con primary |

### 2.2 Custom colors

Acentos fuera del esquema Material, alineados a la paleta canónica
tras la cascada Fase 4.

| Variable | Hex | Uso intencionado |
|----------|-----|------------------|
| `CustomColor1` | `#5BA869` | `crayon_green`. Categoría naturaleza |
| `CustomColor2` | `#F46570` | `crayon_red`. Categoría vehículos (reemplazó púrpura) |
| `light_CustomColor1` | `#5BA869` | Mismo que `crayon_green` |
| `light_onCustomColor1` | `#FFFFFF` | |
| `light_CustomColor1Container` | `#DBEFD9` | Soft green tint |
| `light_onCustomColor1Container` | `#0D2912` | |
| `light_CustomColor2` | `#F46570` | Mismo que `crayon_red` |
| `light_onCustomColor2` | `#FFFFFF` | |
| `light_CustomColor2Container` | `#FCDCE0` | Soft red tint |
| `light_onCustomColor2Container` | `#3B0008` | |

### 2.3 Default palette — Contenido (no chrome)

Paleta básica de **contenido para dibujo**, no chrome de UI. Vive en
`Color.kt` por proximidad pero **no debe usarse para fondos, botones o
texto** — eso rompería la separación Material.

| Variable | Hex |
|----------|-----|
| `default_palette_rojo_pastel` | `#FFC0CB` |
| `default_palette_amarillo_pastel` | `#FFF8DC` |
| `default_palette_azul_pastel` | `#C6D9FF` |
| `default_palette_naranja_pastel` | `#FFE0C7` |
| `default_palette_verde_pastel` | `#C8F0C8` |
| `default_palette_morado_pastel` | `#D8B2FF` |
| `default_palette_verde_secundario` | `#008000` |
| `default_palette_morado_secundario` | `#800080` |
| `default_palette_naranja_secundario` | `#FFA500` |
| `default_palette_mamifero_marron` | `#966F56` |
| `default_palette_mamifero_gris` | `#808080` |
| `default_palette_mamifero_naranja` | `#FFA500` |

Las paletas completas del color picker (BASIC, PASTELS, EARTH_TONES,
BRIGHT, GRAYSCALE) viven en
`feature/paintingcanvas/colorPalete/ColorPalette.kt` — son **contenido
del producto**, no tokens de marca.

### 2.4 Tokens semánticos (Material 3 roles)

Tabla de uso recomendado. Consume siempre por rol semántico, no por hex:

| Rol semántico | Para qué usar |
|---------------|---------------|
| `colorScheme.primary` | Acción principal, botón principal, selección activa |
| `colorScheme.onPrimary` | Texto/icono sobre `primary` |
| `colorScheme.primaryContainer` | Fondo destacado, badge, chip seleccionado |
| `colorScheme.onPrimaryContainer` | Texto sobre `primaryContainer` |
| `colorScheme.secondary` | Acento juguetón, CTA secundario |
| `colorScheme.tertiary` | Acento expresivo, momentos celebratorios |
| `colorScheme.error` | Solo errores reales (no warnings ni info) |
| `colorScheme.background` | Fondo de pantalla |
| `colorScheme.surface` | Fondos de tarjetas, contenedores |
| `colorScheme.surfaceVariant` | Surfaces sutiles, divisores suaves |
| `colorScheme.outline` | Bordes y separadores |

### 2.5 CrayonColors (custom semantic tokens)

**Fuente**: [CrayonColors.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/CrayonColors.kt)

Tokens semánticos que **no encajan en roles Material 3** pero pertenecen a
la marca. Si un Composable necesita un color que no es un rol Material y
tampoco existe aquí, **añádelo a `CrayonColors`** antes de hardcodearlo.

#### Play Mode picker gradients

| Token | Hex | Identidad |
|-------|-----|-----------|
| `CrayonColors.PlayMode.blankCanvasGradientStart` | `#B388FF` | Lienzo libre — púrpura creativo |
| `CrayonColors.PlayMode.blankCanvasGradientEnd` | `#7C4DFF` | |
| `CrayonColors.PlayMode.blankCanvasBorder` | `#7C4DFF` | (= gradientEnd) |
| `CrayonColors.PlayMode.templatesGradientStart` | `#80D8FF` | Templates — cian estructurado |
| `CrayonColors.PlayMode.templatesGradientEnd` | `#40C4FF` | |
| `CrayonColors.PlayMode.templatesBorder` | `#40C4FF` | (= gradientEnd) |
| `CrayonColors.PlayMode.adventureGradientStart` | `#FFD180` | Adventure — naranja cálido |
| `CrayonColors.PlayMode.adventureGradientEnd` | `#FFAB40` | |
| `CrayonColors.PlayMode.adventureBorder` | `#FFAB40` | (= gradientEnd) |

#### Category contrast

Texto/icono oscuro sobre gradientes muy soft derivados de `CustomColor1/2`
(alpha 0.15–0.30) — los `onPrimaryContainer`/`onSecondaryContainer` de
Material no dan contraste suficiente sobre estos fondos low-alpha.

| Token | Hex | Uso |
|-------|-----|-----|
| `CrayonColors.CategoryContrast.natureDark` | `#2D4A00` | Verde oscuro sobre fondo nature |
| `CrayonColors.CategoryContrast.vehiclesDark` | `#3D2256` | Púrpura oscuro sobre fondo vehicles |

---

## 3. Typography tokens

**Fuente**: [Type.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Type.kt)

### 3.1 Font families (primitivos)

| Token | Recurso | Pesos disponibles | Uso |
|-------|---------|-------------------|-----|
| `FredokaFontFamily` | `R.font.fredoka_*` | Medium (500), SemiBold (600), Bold (700) | Display + Headline |
| `NunitoFontFamily` | `R.font.nunito_*` | Normal (400), Medium (500), Bold (700), ExtraBold (800) | Title + Body + Label |

### 3.2 Escala tipográfica (semántica)

Todos los valores extraídos literal de `Type.kt`:

| Token | Family | Weight | Size | Line height | Letter spacing |
|-------|--------|--------|------|-------------|----------------|
| `displayLarge` | Fredoka | Bold | 72sp | 80sp | -0.5sp |
| `displayMedium` | Fredoka | Bold | 56sp | 64sp | -0.25sp |
| `displaySmall` | Fredoka | Bold | 44sp | 52sp | 0sp |
| `headlineLarge` | Fredoka | Bold | 40sp | 48sp | 0sp |
| `headlineMedium` | Fredoka | SemiBold | 32sp | 40sp | 0sp |
| `headlineSmall` | Fredoka | SemiBold | 28sp | 36sp | 0sp |
| `titleLarge` | Nunito | Medium | 22sp | 28sp | 0sp |
| `titleMedium` | Nunito | Medium | 16sp | 24sp | 0.15sp |
| `titleSmall` | Nunito | Medium | 14sp | 20sp | 0.1sp |
| `bodyLarge` | Nunito | Normal | 18sp | 26sp | 0.5sp |
| `bodyMedium` | Nunito | Normal | 14sp | 20sp | 0.25sp |
| `bodySmall` | Nunito | Normal | 12sp | 16sp | 0.4sp |
| `labelLarge` | Nunito | Medium | 14sp | 20sp | 0.1sp |
| `labelMedium` | Nunito | Medium | 12sp | 16sp | 0.5sp |
| `labelSmall` | Nunito | Medium | 11sp | 16sp | 0.5sp |

**Notas**:
- `bodyLarge` está deliberadamente en `18sp` (no `16sp` Material default)
  para mejor legibilidad en audiencia infantil/familiar.
- `displayLarge` `72sp` es coherente con captions de Play Store
  (`48-60pt`); para marketing, escalar proporcionalmente al canvas final.

---

## 4. Shape tokens

**Fuente**: [Shape.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Shape.kt)

### 4.1 Material 3 standard

| Token | Radio | Uso |
|-------|-------|-----|
| `shapes.extraSmall` | `4.dp` | Elementos muy pequeños |
| `shapes.small` | `8.dp` | Chips, badges |
| `shapes.medium` | `16.dp` | Cards, buttons, inputs |
| `shapes.large` | `20.dp` | Modals, bottom sheets |
| `shapes.extraLarge` | `32.dp` | Full-screen dialogs, hero |

> Crayon usa radios **más generosos** que Material default
> (`12 → 16`, `16 → 20`, `28 → 32`) por decisión de marca: más redondeado
> = más amigable para niños.

### 4.2 CrayonShapes (custom)

| Token | Radio | Uso |
|-------|-------|-----|
| `CrayonShapes.canvasContainer` | `32.dp` | Contenedor del lienzo |
| `CrayonShapes.toolButton` | `12.dp` | Botones de herramientas |
| `CrayonShapes.colorPicker` | `24.dp` | Picker de colores |
| `CrayonShapes.paintingCard` | `20.dp` | Cards de galería |
| `CrayonShapes.categoryHeader` | `16.dp` | Headers de categoría |
| `CrayonShapes.successOverlay` | `24.dp` | Overlay de éxito |
| `CrayonShapes.errorMessage` | `16.dp` | Mensaje de error |
| `CrayonShapes.bottomSheet` | top `28.dp`, bottom `0.dp` | Bottom sheets |
| `CrayonShapes.toolbarPill` | `28.dp` | Pill para preview de grosor |
| `CrayonShapes.toolGroupContainer` | `20.dp` | Container de herramientas agrupadas |
| `CrayonShapes.colorButtonRest` | `28.dp` | Pill en reposo |
| `CrayonShapes.colorButtonPressed` | `20.dp` | Más circular cuando pressed |

> Para círculo perfecto usar `androidx.compose.foundation.shape.CircleShape`
> directamente — no hay token dedicado.

---

## 5. Motion tokens

**Fuente**: [Animations.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Animations.kt)
· Helpers de transición: [CategoryAnimations.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/CategoryAnimations.kt)

### 5.1 Spring specs

| Token | Spec | Uso |
|-------|------|-----|
| `CrayonAnimations.scaleSpring` | `MediumBouncy` + `StiffnessLow` | Press / scale en botones y cards |
| `CrayonAnimations.rotationSpring` | `LowBouncy` + `StiffnessMedium` | Rotación de iconos (expand/collapse) |
| `CrayonAnimations.colorButtonPressSpring` | `MediumBouncy` + `StiffnessMedium` | Morphing de botón de color |
| `CrayonAnimations.toolbarPressSpring` | `dampingRatio = 0.5f`, `stiffness = 200f` | Press en toolbar |
| `CrayonAnimations.toolbarSelectionSpring` | `dampingRatio = 0.5f`, `stiffness = 400f` | Selección en toolbar |

### 5.2 Tween specs

| Token | Duración | Uso |
|-------|----------|-----|
| `CrayonAnimations.colorTween` | `300ms` | Transición de color (Color animation) |

### 5.3 Scale constants

| Token | Valor | Uso |
|-------|-------|-----|
| `CrayonAnimations.DEFAULT_SCALE` | `1.0f` | Estado en reposo |
| `CrayonAnimations.PRESSED_SCALE` | `0.9f` | Botón presionado |
| `CrayonAnimations.SUCCESS_SCALE` | `1.3f` | Feedback de éxito |
| `CrayonAnimations.TOOLBAR_PRESSED_SCALE` | `0.85f` | Press en toolbar |
| `CrayonAnimations.TOOLBAR_SELECTED_SCALE` | `1.15f` | Selección en toolbar |
| `CrayonAnimations.DISABLED_SCALE` | `0.9f` | Estado disabled |
| `CrayonAnimations.DISABLED_ALPHA` | `0.4f` | Alpha en disabled |

### 5.4 Duration constants

| Token | Valor | Uso |
|-------|-------|-----|
| `CrayonAnimations.AUTO_DISMISS_SHORT_MS` | `1500L` | Auto-hide de magnifier y overlays cortos |
| `CrayonAnimations.AUTO_DISMISS_LONG_MS` | `3000L` | Auto-dismiss de error overlays |
| `CrayonAnimations.STAGGER_STEP_MS` | `50` | Delay por item en stagger de enter transitions |
| `CrayonAnimations.WAVY_LINE_DURATION_MS` | `2000` | Animación de línea wavy |
| `CrayonAnimations.COLOR_SPLASH_DURATION_MS` | `400` | Color splash effect |

### 5.5 Helpers de transición (CategoryAnimations)

Para animaciones complejas que combinan varios specs, hay helpers
agrupados en `CategoryAnimations`:

| Helper | Devuelve | Uso |
|--------|----------|-----|
| `CategoryAnimations.animateIconRotation(isExpanded)` | `Float` | Rotación 0°↔180° con `LowBouncy` spring |
| `CategoryAnimations.cardEnterTransition(index)` | `EnterTransition` | Fade+expand+scale staggered (200ms × index × `STAGGER_STEP_MS`) |
| `CategoryAnimations.cardExitTransition` | `ExitTransition` | Fade+shrink rápido (150ms) |

### 5.6 Modifier helper

```kotlin
Modifier.bounceClickable(enabled = true) { onClick() }
```

Wrapper sobre `scaleSpring` + `PRESSED_SCALE`. Definido en
[Animations.kt:78](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Animations.kt).

Más contexto y ejemplos visuales en
[UI_DESIGN_SYSTEM.md](UI_DESIGN_SYSTEM.md#use-expressive-animations).

---

## 6. Spacing tokens

**No existen aún tokens de spacing centralizados.** Los `.dp` viven inline
en cada Composable. Esta es una **brecha conocida**.

Convenciones observadas (no formalizadas):

| Uso típico | Valor común |
|------------|-------------|
| Padding interno tight | `4.dp`, `8.dp` |
| Padding interno standard | `12.dp`, `16.dp` |
| Padding de pantalla | `16.dp`, `24.dp` |
| Separación entre secciones | `24.dp`, `32.dp` |

**Propuesta** (no implementada — solo recomendación):

```kotlin
object CrayonSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
}
```

Si se aborda, hacer en PR separado y revisar consumo en todo `feature/`.

---

## 7. Token mapping (código → símbolo)

| Token | Archivo | Símbolo |
|-------|---------|---------|
| Color primitives | [Color.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Color.kt) | `md_theme_light_*`, `light_Custom*`, `default_palette_*` |
| Color scheme | [Theme.kt:16](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Theme.kt) | `LightColors` |
| Custom semantic colors | [CrayonColors.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/CrayonColors.kt) | `CrayonColors.PlayMode.*`, `CrayonColors.CategoryContrast.*` |
| Animations / motion | [Animations.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Animations.kt) | `CrayonAnimations`, `bounceClickable` modifier |
| Composed transitions | [CategoryAnimations.kt](../feature/common/src/main/java/com/pdaa/crayon/common/theme/CategoryAnimations.kt) | `CategoryAnimations` |
| Typography | [Type.kt:28](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Type.kt) | `Typography` |
| Font families | [Type.kt:12](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Type.kt) | `NunitoFontFamily`, `FredokaFontFamily` |
| Shapes standard | [Shape.kt:10](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Shape.kt) | `Shapes` |
| Shapes custom | [Shape.kt:28](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Shape.kt) | `CrayonShapes` |
| Theme provider | [Theme.kt:48](../feature/common/src/main/java/com/pdaa/crayon/common/theme/Theme.kt) | `CrayonTheme` |

---

## 8. Cómo añadir un token nuevo

1. **Decidir si es primitivo o semántico.**
   - ¿Existe ya un rol Material que aplique? → no añadas, reutiliza.
   - ¿Es un valor único de una pantalla? → no es un token, mantenlo local.
   - ¿Se va a reusar en >1 sitio o tiene significado de marca? → token.

2. **Añadirlo en `Color.kt` / `Type.kt` / `Shape.kt`** con nombre semántico
   (`playModeBlankGradient`, no `purpleGradient`).

3. **Si es color**, también componer en `LightColors` (Theme.kt:16) si va
   a integrarse al `colorScheme`. Si es un slot fuera del Material scheme,
   exponer como propiedad de `CrayonShapes`-style.

4. **Actualizar este doc** — añadir fila a la tabla apropiada con el hex
   o valor exacto.

5. **Refactor inline → token** en los call sites que lo motivaron.

6. **Verificar contra BRANDING.md** que el nuevo token respeta los
   anti-patrones (no neón gratuito, no choque con paleta cálida, etc).

---

## 9. Roadmap de tokens

| Prioridad | Item |
|-----------|------|
| 🟡 Media | Definir `CrayonSpacing` con escala xxs–xxl |
| 🟡 Media | Renombrar `CustomColor1/2` a nombres semánticos de marca |
| 🟢 Baja | Definir paleta dark theme (slots `md_theme_dark_*`) |
| 🟢 Baja | Export a JSON / Style Dictionary para sincronizar Figma |
| 🟢 Baja | Generar librería Figma desde estos tokens (skill `figma:figma-generate-library`) |

---

## 10. Referencias cruzadas

- **Estrategia y filosofía de marca**: [docs/BRANDING.md](BRANDING.md)
- **Cómo aplicar el theme en Compose**: [docs/UI_DESIGN_SYSTEM.md](UI_DESIGN_SYSTEM.md)
- **Implementación del módulo theme**: [feature/common/README.md](../feature/common/README.md)
- **Reglas globales del proyecto**: [CLAUDE.md](../CLAUDE.md)
