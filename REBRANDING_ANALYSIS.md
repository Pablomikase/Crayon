# Reporte de Branding y Pantallas — Crayon

> Documento de referencia para el rebranding de la aplicación Crayon.
> Generado el 2026-05-17.

---

## Índice

1. [Identidad visual y de marca](#parte-1--identidad-visual-y-de-marca)
   1. [Paleta canónica](#11-paleta-canónica-caja-de-crayolas)
   2. [Tipografía](#12-tipografía)
   3. [Shapes](#13-shapes)
   4. [Iconografía y assets](#14-iconografía-y-assets)
   5. [Misión, visión y posicionamiento](#15-misión-visión-y-posicionamiento)
   6. [Material 3 Expressive](#16-material-3-expressive)
2. [Mapa completo de pantallas](#parte-2--mapa-completo-de-pantallas)
   1. [Rutas top-level](#21-rutas-top-level)
   2. [Dashboard](#22-dashboard-featuredashboard)
   3. [Home](#23-home-featurehome)
   4. [Canvas](#24-canvas-featurepaintingcanvas)
   5. [Paintings](#25-paintings-featurepaintings)
   6. [Painting Detail](#26-painting-detail-featurepaintingdetail)
   7. [Common](#27-common-featurecommon)
   8. [Flujo típico de usuario](#28-flujo-típico-de-usuario-niño)
   9. [Eventos de analytics](#29-eventos-analytics-clave)
3. [Insumos para el rebranding](#parte-3--insumos-para-el-rebranding)
4. [Anexos](#anexos)
   - [Referencias de archivos clave](#a1-referencias-de-archivos-clave)
   - [Brechas conocidas de marca](#a2-brechas-conocidas-de-marca-backlog)
   - [Paleta de marketing](#a3-paleta-de-marketing-play-store-screenshots)

---

# PARTE 1 — IDENTIDAD VISUAL Y DE MARCA

## 1.1 Paleta canónica ("Caja de Crayolas")

Derivada del ícono **C-Stroke** (rebrand mayo 2026). Es la **fuente única de verdad** para todas las expresiones visuales de Crayon.

**Archivo**: `feature/common/src/main/java/com/pdaa/crayon/common/theme/Color.kt` (líneas 55-59)

| Token | Hex | Rol de marca |
|---|---|---|
| `crayon_blue` | `#4F86D2` | Color ancla principal — acciones primarias, aspiracional |
| `crayon_red` | `#F46570` | Acento expresivo cálido — celebración, categoría vehículos |
| `crayon_yellow` | `#F4C842` | Alegría y CTAs suaves, secundario |
| `crayon_green` | `#5BA869` | Naturaleza y refresco — categoría nature |
| `crayon_ink` | `#1A1A1A` | Outlines y texto fuerte sobre fondos claros |
| Fondo de marca | `#FFFFFF` | Blanco puro — sin warm secundario |

**Por qué cinco colores**: son exactamente los presentes en el ícono (4 trazos del crayón + outline). Cream y naranja **deliberadamente excluidos** porque no aparecen en el ícono.

### Mapeo Material 3 (light theme único)

No hay dark theme implementado aún.

| Rol Material 3 | Hex | Origen |
|---|---|---|
| `primary` | `#4F86D2` | crayon_blue |
| `onPrimary` | `#FFFFFF` | — |
| `primaryContainer` | `#DCE9F8` | Soft blue tint |
| `secondary` | `#F4C842` | crayon_yellow |
| `onSecondary` | `#1A1A1A` | crayon_ink (AA sobre amarillo) |
| `secondaryContainer` | `#FFF4D1` | Soft yellow tint |
| `tertiary` | `#F46570` | crayon_red |
| `onTertiary` | `#FFFFFF` | — |
| `tertiaryContainer` | `#FFE3E6` | Soft pink |
| `error` | `#DC2626` | Solo errores reales |
| `background` / `surface` | `#FCFCFF` | Fondo casi blanco |
| `onBackground` / `onSurface` | `#1A1A1A` | crayon_ink |
| `seed` | `#4F86D2` | Para Material You |

### Colores custom semánticos

**Archivo**: `CrayonColors.kt`

- **CustomColor1** = `#5BA869` (nature) + container `#DBEFD9`
- **CustomColor2** = `#F46570` (vehicles) + container `#FCDCE0`
- **natureDark** = `#2D4A00` / **vehiclesDark** = `#5C1F22` (texto sobre tints)

### Gradientes PlayMode (⚠️ off-brand, brecha media)

| Modo | Start | End |
|---|---|---|
| Blank Canvas | `#B388FF` | `#7C4DFF` |
| Templates | `#80D8FF` | `#40C4FF` |
| Adventure | `#FFD180` | `#FFAB40` |

Aún no se alinearon a la paleta canónica.

### Paleta de contenido de dibujo (91 colores)

**Archivo**: `feature/common/src/main/java/com/pdaa/crayon/common/utils/ColorPalette.kt`

Estas **NO son tokens de marca**, son contenido para el niño.

| Categoría | Cantidad | Ejemplos |
|---|---|---|
| BASIC | 18 | Red `#FF0000`, Green `#00FF00`, Blue `#0000FF` |
| PASTELS | 20 | Pink `#FFC0CB`, Lavender `#D8B2FF`, Mint `#C8F0C8` |
| EARTH_TONES | 18 | Brown `#966F56`, Tan `#D2B48C`, Olive `#808000` |
| BRIGHT | 20 | Purple `#800080`, Orange `#FFA500`, Hot Pink `#FF1493` |
| GRAYSCALE | 15 | Black → White (escala completa) |

---

## 1.2 Tipografía

**Archivo**: `feature/common/src/main/java/com/pdaa/crayon/common/theme/Type.kt`

| Familia | Pesos | Uso |
|---|---|---|
| **Fredoka** | Medium (500), SemiBold (600), Bold (700) | Display + Headline (44–72sp), redondeada y amigable |
| **Nunito** | Regular (400), Medium (500), Bold (700), ExtraBold (800) | Title + Body + Label (11–22sp), legibilidad infantil |

### Escala tipográfica (Material 3 Expressive, 13 estilos)

**Display** (Fredoka Bold):
- `displayLarge` 72sp / 80sp / -0.5
- `displayMedium` 56sp / 64sp / -0.25
- `displaySmall` 44sp / 52sp / 0

**Headline** (Fredoka):
- `headlineLarge` Bold 40sp / 48sp
- `headlineMedium` SemiBold 32sp / 40sp
- `headlineSmall` SemiBold 28sp / 36sp

**Title** (Nunito Medium):
- `titleLarge` 22sp / 28sp
- `titleMedium` 16sp / 24sp / +0.15
- `titleSmall` 14sp / 20sp / +0.1

**Body** (Nunito Normal):
- `bodyLarge` **18sp** / 26sp / +0.5 — *deliberadamente aumentado desde 16sp estándar para legibilidad infantil*
- `bodyMedium` 14sp / 20sp / +0.25
- `bodySmall` 12sp / 16sp / +0.4

**Label** (Nunito Medium):
- `labelLarge` 14sp / 20sp / +0.1
- `labelMedium` 12sp / 16sp / +0.5
- `labelSmall` 11sp / 16sp / +0.5

### Archivos de fuentes

Ubicación: `feature/common/src/main/res/font/`
- `fredoka_medium.ttf`, `fredoka_semibold.ttf`, `fredoka_bold.ttf`
- `nunito_regular.ttf`, `nunito_medium.ttf`, `nunito_bold.ttf`, `nunito_extrabold.ttf`

---

## 1.3 Shapes

**Archivo**: `feature/common/src/main/java/com/pdaa/crayon/common/theme/Shape.kt`

Radios más generosos que Material default — **más redondeado = más amigable para niños**.

### Shapes Material 3 estándar
| Token | Radio | Uso |
|---|---|---|
| extraSmall | 4dp | Elementos muy pequeños |
| small | 8dp | Chips, badges |
| **medium** | **16dp** | Cards, buttons, inputs (default M3 era 12) |
| **large** | **20dp** | Modals, bottom sheets (default M3 era 16) |
| **extraLarge** | **32dp** | Full-screen dialogs, hero (default M3 era 28) |

### CrayonShapes personalizadas
| Token | Radio | Uso |
|---|---|---|
| canvasContainer | 32dp | Contenedor del lienzo |
| toolButton | 12dp | Botones de herramientas |
| colorPicker | 24dp | Picker de colores |
| paintingCard | 20dp | Cards de galería |
| categoryHeader | 16dp | Headers de categoría |
| successOverlay | 24dp | Overlay de éxito |
| errorMessage | 16dp | Mensaje de error |
| bottomSheet | top 28dp / bottom 0dp | Bottom sheets |
| toolbarPill | 28dp | Pill preview de grosor |
| toolGroupContainer | 20dp | Container herramientas agrupadas |
| colorButtonRest | 28dp | Pill en reposo |
| colorButtonPressed | 20dp | Más circular cuando pressed |

---

## 1.4 Iconografía y assets

### App icon — C-Stroke (actualizado mayo 2026)

| Componente | Ubicación |
|---|---|
| Legacy icon | `app/src/main/res/mipmap-*/ic_launcher{,_round}.png` |
| Adaptive icon | `app/src/main/res/mipmap-anydpi-v26/ic_launcher{,_round}.xml` |
| Foreground | `app/src/main/res/mipmap-*/ic_launcher_foreground.png` |
| Monochrome (Android 13+) | `app/src/main/res/mipmap-*/ic_launcher_monochrome.png` |

Especificación: fondo blanco puro; foreground es una "C" con 4 trazos en `crayon_blue` / `crayon_red` / `crayon_yellow` / `crayon_green`; outline `crayon_ink`.

### Play Store icon
`marketing/icons/crayon_playstore_512.png` — generado vía pipeline Node (`marketing/icons/*.mjs`).

### Ícono lápices
`app/src/main/res/drawable/ic_pencils.xml` — vector con 4 lápices en colores de marca.

### Animaciones Lottie

Ubicación: `app/src/main/res/raw/*.json`

| Animación | Archivo | Uso |
|---|---|---|
| Astronauta | `astronauta.json` | Celebración, juego |
| Fantasma | `fantasma.json` | Feedback, overlays |
| Drawing | `drawing.json` | Onboarding, intro |
| Empty Box | `empty_box.json` | Galería vacía |
| Save Success | `save_success.json` | Al guardar dibujo |

> ⚠️ **Mascota canónica aún por definir** — brecha alta del backlog de marca.

### Pipeline de regeneración

`marketing/icons/` con scripts Node:
- `playstore-icon.mjs` — 512×512
- `process-foreground.mjs` — foreground adaptive
- `process-monochrome.mjs` — monochrome
- `process-crayons.mjs` — trio de crayones
- `normalize-and-resize.mjs` — múltiples densidades

---

## 1.5 Misión, visión y posicionamiento

### Definición core

> **Crayon es un refugio creativo para niños no-lectores (3–7 años).** Una app de dibujo y pintura **sin anuncios, sin compras, sin streaks, sin comparación social**. El niño dibuja a su ritmo, sobre plantillas SVG o lienzo libre, y sus creaciones viven privadas en su dispositivo.
>
> — `docs/BRANDING.md:13`

### Promesa de marca

> *"Un espacio de calma donde el niño crea a su ritmo, sin nadie mirándolo competir."*

### Audiencia

| Segmento | Descripción | Implicaciones de diseño |
|---|---|---|
| **Primaria — niños no-lectores** | 3–7 años, pre-readers | Visual-first: emoji, icono, animación, sonido. Texto solo como último recurso. Si necesario: una sola palabra gigante ("¡Sí!", "Oops", "Listo"). |
| **Secundaria — padres** | Adultos responsables | Copy cálido, no comercial, filosófico, sin culpa. "Su peque", no "el usuario". Honesto sobre lo que NO hace. |

### 7 principios filosóficos (brújula de decisiones)

`docs/ROADMAP.md:9-19`

1. **Audiencia no-lectora** — comunicación visual, animada, sonora. Texto solo para padres.
2. **Sin ranking ni comparación social** — ningún niño se siente que "va perdiendo".
3. **Sin gamification tóxico** — nada de streaks punitivos, FOMO, notificaciones culpabilizadoras.
4. **Process over result** — celebramos el "cómo dibuja", no "qué tan bien queda".
5. **Refuerzo positivo emergente** — recompensa vive como detalle (mariposa Lottie), no trofeo acumulable.
6. **Mental health first** — la app promueve flujo, no ansiedad.
7. **Parental control real** — límites de tiempo y privacidad de datos son sagrados.

### Anti-patrones (lo que NO entra)

- ❌ Streaks visibles al niño ("llevas 7 días dibujando")
- ❌ Ranking entre usuarios ("top dibujantes de la semana")
- ❌ Sharing social desde el niño (padre puede exportar; niño nunca ve "compartir")
- ❌ Notificaciones culpabilizadoras ("te perdiste el dibujo de hoy")
- ❌ Paywall, ads, compras in-app
- ❌ Play Games, sign-in, cloud sync, cuenta
- ❌ Colores neón saturados como default
- ❌ Texto extenso en UI del niño
- ❌ Emoji en captions de marketing para padres

### Tono de voz — ejemplos canónicos

| ✅ Correcto | ❌ Evitar |
|---|---|
| "A su ritmo, sin prisa" | "Practica todos los días" |
| "Una galería solo suya" | "Comparte tus mejores dibujos" |
| "Refugio creativo" | "La mejor app de dibujo para niños" |
| "Su lienzo, su decisión" | "100+ plantillas profesionales" |

**Idioma**: docs y copy en español (es-419) e inglés (en-US). Código y comentarios siempre en inglés. **Nunca mezclar en un mismo archivo**.

---

## 1.6 Material 3 Expressive

Expansión M3 (mayo 2025): paletas tonales profundas, fuentes variables, shapes expresivas, motion mejorada. Perfecto para audiencia infantil.

### Theme provider

```kotlin
@Composable
fun CrayonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
)
```

`feature/common/src/main/java/com/pdaa/crayon/common/theme/Theme.kt:32-46`

Soporta dynamic color (Material You, Android 12+), edge-to-edge, Material3 1.5.0-alpha10.

### Animaciones spring

`feature/common/src/main/java/com/pdaa/crayon/common/theme/Animations.kt`

| Spring spec | Damping | Stiffness | Uso |
|---|---|---|---|
| scaleSpring | MediumBouncy | Low | Press en botones/cards (0.9x) |
| rotationSpring | LowBouncy | Medium | Rotación expand/collapse |
| colorButtonPressSpring | MediumBouncy | Medium | Morphing color button |
| toolbarPressSpring | 0.5 | 200 | Press toolbar |
| toolbarSelectionSpring | 0.5 | 400 | Selección toolbar |

**Constantes de escala**: DEFAULT 1.0 / PRESSED 0.9 / SUCCESS 1.3 / TOOLBAR_PRESSED 0.85 / TOOLBAR_SELECTED 1.15.

### Patrones de feedback

**Success**: overlay Lottie full-screen + black 30% scrim, animación 300dp centrada, auto-dismiss 2.5s, bloquea interacción. Button: scale spring + color Gray→Action→Green + icon Save→Check + 360° rotation.

**Error**: emoji 32sp (😢, 😕) + "Oops!" + top-center + bright error container + auto-dismiss 3s.

**Timings**: `AUTO_DISMISS_SHORT_MS` 1500ms / `AUTO_DISMISS_LONG_MS` 3000ms / `STAGGER_STEP_MS` 50ms.

---

# PARTE 2 — MAPA COMPLETO DE PANTALLAS

Arquitectura: **Single Activity + NavDisplay (Compose Navigation 3)**. `MainActivity.kt` aloja 3 NavKeys + manejo de permisos de notificación en primer arranque.

## 2.1 Rutas top-level

| NavKey | Param | Destino |
|---|---|---|
| `DashboardKey` | — | Dashboard root con bottom nav adaptativo |
| `CanvasKey(drawingId)` | `String?` | Canvas de dibujo (null = blanco) |
| `PaintingsListDetailKey(paintingId)` | `String?` | Galería con list-detail adaptativo |

## 2.2 Dashboard (`feature/dashboard`)

### Dashboard Root

**Archivo**: `DashboardRoot.kt:54-175` · **Ruta**: `DashboardKey`

**Objetivo**: Contenedor raíz con navegación inferior adaptativa (bottom nav móvil, rail tablet, drawer desktop). Alterna entre HOME / DRAWINGS / PAINTINGS.

**Componentes**:
- `NavigationSuiteScaffoldLayout` (adaptive)
- `AnimatedContent` con fade-through entre tabs
- Estado `selectedScreenName` con `rememberSaveable`

**ViewModel**: `DashboardViewModel` — carga lista de drawings (remote + local), gestiona descarga SVG, observa sync diaria.

**Interacciones**: tap en nav item cambia tab + animación + log analytics.

### Drawings Catalog

**Archivo**: `DrawingCell.kt:76-144` · **Ubicación**: tab DRAWINGS dentro de Dashboard

**Objetivo**: Catálogo expandible de plantillas por categorías (Animales, Naturaleza, Comida, Vehículos, Personajes, Objetos). FAB navega al canvas con drawing seleccionado.

**Componentes**:
- `Scaffold` + FAB
- `FilteredDrawingsCatalog` (nuevo) o `ExpandableDrawingsCatalog` (fallback)
- `DrawingCell` con cascada: imagen local → URL remota → cache → placeholder emoji
- Estados: loading (spinner) / error (😕) / vacío (🎨) / filtrado / normal

**ViewModel**: `DashboardViewModel`

**Interacciones**: tap drawing → selecciona · tap FAB → navega a canvas · tap category chip → filtra · tap category header → expande.

### Drawing Loading Screen

**Archivo**: `DrawingLoadingScreen.kt:52-114` · **Mostrada en**: `CanvasEntry` cuando drawing es remoto sin descargar

**Objetivo**: Pantalla transitoria que descarga SVG remoto, con animación kid-friendly. Auto-navega en éxito, vuelve atrás con "Oops!" en error.

**Componentes**: `Surface` full-screen · `CrayonLoadingIndicator` 96dp · error overlay 3s auto-dismiss.

**ViewModel**: `DashboardViewModel.downloadManager` (DrawingDownloadManager).

## 2.3 Home (`feature/home`)

### Home Screen

**Archivo**: `HomeScreen.kt:50-306` · **Ubicación**: tab HOME

**Objetivo**: Pantalla de inicio con descubrimiento. Carruseles + hero de PlayMode. Diseñada para no-lectores con animaciones staggered.

**Componentes**:
- Gradient background `primaryContainer → surface`
- **PlayModeHero** — 3 cards icónicas:
  - Blank Canvas ✏️ (disponible)
  - Templates 📋 (disponible)
  - Adventure 🗺️ (TBD)
- **RecentPaintingsCarousel** (Material 3 `HorizontalMultiBrowseCarousel`)
- **NewDrawingsCarousel** con badge "NEW"
- **SuggestedDrawingsCarousel**
- **CategoriesGrid**
- `LazyColumn` + `AnimatedVisibility` staggered (50ms)

**ViewModel**: `HomeViewModel`
- Observa `paintingDataSource.getAllPaintings()` (recientes)
- Observa `drawingDataSource.getAllDrawings()`
- `triggerDailySyncIfNeeded()`

**Interacciones**:
- PlayMode Blank → `CanvasKey(null)`
- PlayMode Templates → tab DRAWINGS
- PlayMode Adventure → TBD
- Tap painting → detalle
- Tap drawing → canvas
- Tap categoría → tab DRAWINGS

## 2.4 Canvas (`feature/paintingcanvas`)

### Canvas Screen

**Archivo**: `CanvasScreen.kt:45-151` · **Ruta**: `CanvasKey(drawingId)`

**Objetivo**: Pantalla de dibujo principal. Permite al niño dibujar libremente sobre plantilla SVG o lienzo en blanco.

**Componentes**:
- TopAppBar: back (CircleShape) · `MirrorToggleButton` · `TopBarSaveButton`
- `DrawingDesk`:
  - `PaintCreator` — canvas drawing
  - `ExpressiveBottomToolbar` / `ExpressiveSideToolbar` (adaptive)
  - `ToolConfiguratorBottomSheet` — color + stroke width
  - `MagnifierView` — lupa
  - `MirrorAxisIndicator`

**ViewModel**: `EditorViewModel(drawing)`
- `uiState: StateFlow<EditorState>` (objects, tool, color, width, mirror)
- `isSaving`, `showSuccessAnimation`, `showNotificationPermissionDialog`

**Eventos**: Stroke · ToolSelected · ColorSelected · StrokeWidthChanged · Undo · Redo · ToggleMirror.

**Save flow**: captura bounds → serializa strokes → guarda en Room → primera del día sin notificaciones muestra dialog permisos.

## 2.5 Paintings (`feature/paintings`)

### Paintings List-Detail Screen

**Archivo**: `PaintingsListDetailScreen.kt:40-126` · **Ruta**: `PaintingsListDetailKey(initialPaintingId)`

**Objetivo**: Host adaptativo (`ListDetailPaneScaffold`) que combina galería + detalle. Móvil: navega entre panes. Tablet/desktop: side-by-side.

**Componentes**:
- listPane → `PaintingsScreen`
- detailPane → `PaintingDetailScreen`
- BackHandler · Navigator (mantiene selection)
- Empty state cuando expandido sin selección

### Paintings Screen (Gallery)

**Archivo**: `PaintingsScreen.kt:30-133`

**Objetivo**: Galería staggered grid agrupada por categoría (Lienzo en Blanco + plantillas). Headers colapsables con thumbnail del template source.

**Componentes**:
- `LazyVerticalStaggeredGrid` adaptive (minSize 180dp)
- `VisualCategoryHeader` (emoji + name + count + thumbnail + toggle)
- `PaintingCard` con `AnimatedVisibility` (cascada staggered)
- Estados: loading / error / empty (🎨 "No hay pinturas todavía")

**ViewModel**: `PaintingsViewModel`
- Combine `paintingDataSource` + `drawingDataSource`
- Group paintings by drawing template
- `toggleCategory(name)`

**Default expansion**: Blank Canvas expanded · primer template expanded · resto collapsed.

## 2.6 Painting Detail (`feature/paintingdetail`)

### Painting Detail Screen

**Archivo**: `PaintingDetailScreen.kt:64-182`

**Objetivo**: Viewer full-screen de una pintura con opciones de borrado y confirmación.

**Componentes**:
- `Scaffold` con topBar condicional:
  - `showTopBar=true` (standalone): TopAppBar back + delete
  - `showTopBar=false` (embedded): Delete FAB
- `AsyncImage` (ContentScale.Fit)
- **Delete Confirmation Overlay**: 🗑️ 80sp + "¿Borrar pintura?" + ✗/✓
- **Delete Success Overlay**: ✓ 120sp + auto-dismiss 1s
- **Delete Error Overlay**: error surface + auto-dismiss 3s

**ViewModel**: `PaintingDetailViewModel(paintingId)`
- `paintingState: StateFlow<PaintingDetailState>` (sealed: Loading / Success / Error)
- `showDeleteConfirmation`, `deleteSuccess`, `deleteError`

## 2.7 Common (`feature/common`)

No es una screen. Provee componentes y recursos compartidos:

- **CrayonLoadingIndicator** — spinner playful
- **ImageLoadingIndicator**, **ImageErrorBadge**
- **CrayonTheme** — Material 3 Expressive
- **CategoryAnimations** — staggered enter/exit
- **AnalyticsManager** — Firebase Analytics

## 2.8 Flujo típico de usuario (niño)

```
App → MainActivity → DashboardKey (HOME default)
  │
  ├─ HOME: PlayMode + carruseles
  │    ├─ "Plantillas" ────────────► tab DRAWINGS
  │    ├─ "Lienzo en Blanco" ──────► CanvasKey(null)
  │    └─ painting en carrusel ────► PaintingsListDetailKey(id)
  │
  ├─ DRAWINGS: grid por categorías
  │    └─ tap drawing → FAB ───────► CanvasKey(id)
  │         └─ si remoto sin descargar:
  │              DrawingLoadingScreen ─► CanvasScreen
  │
  ├─ Canvas: dibujar → save
  │    └─ success Lottie + (primer save del día) → permisos notif
  │
  └─ PAINTINGS: galería agrupada
       └─ tap painting → PaintingDetailScreen
            └─ delete → confirmación → success → back
```

## 2.9 Eventos analytics clave

- `logHomeScreenOpened`
- `logDrawingsCatalogOpened`
- `logNewDrawingExplored(drawing)`
- `logSuggestedDrawingSelected(drawing)`
- `logPaintingDetailOpened(id, name)`
- `logPaintingDeleted(id, name)`
- `logDrawingSaved`
- `logFabPressedWithoutDrawingSelected`

### Tabla de ViewModels y estados

| ViewModel | Scope | State | Métodos clave |
|---|---|---|---|
| `DashboardViewModel` | Dashboard | `DrawingListState` | requestDrawingsList, onDrawingSelected, toggleDrawingCategory, isDrawingDownloaded |
| `HomeViewModel` | HomeScreen | `HomeState` | loadHomeData, observeSyncStatus, triggerDailySyncIfNeeded |
| `PaintingsViewModel` | PaintingsScreen | `PaintingsListState` | requestPaintingsList, toggleCategory |
| `PaintingDetailViewModel` | PaintingDetailScreen | `PaintingDetailState` (sealed) | loadPainting, showDeleteConfirmation, deletePainting |
| `EditorViewModel` | CanvasScreen | `EditorState` | handleEvent, savePaint |

### Estados especiales / edge cases

1. **First Launch Notification Permission** — `MainActivity` → `LaunchedEffect` → `NotificationPermissionManager` (Android 13+)
2. **Remote Drawing Download** — `CanvasEntry` → `DrawingLoadingScreen` → success/error
3. **Adaptive UI** — `DashboardRoot` adapta NavigationSuite a móvil/tablet/desktop
4. **Configuration Changes** — `rememberSaveable` preserva selectedScreenName, showHeader flags, selectedDrawingId
5. **Mirror Mode** — `EditorViewModel.isMirrorMode` duplica strokes en eje Y
6. **Delete Confirmation** — `PaintingDetailScreen` con overlay 🗑️ + ✓
7. **Staggered Entry** — `HomeScreen` one-shot via `rememberSaveable`

---

# PARTE 3 — INSUMOS PARA EL REBRANDING

Con todo lo anterior, las decisiones a tomar para arrancar son:

### Preguntas clave

1. **Dirección del rebrand**
   - Cambio total (paleta + tipografía + ícono)
   - Refresh visual manteniendo C-Stroke y Fredoka/Nunito
   - Solo refresh de paleta (mantener tipografía e ícono)

2. **Filosofía**
   - Mantener promesa de marca (refugio creativo, no-lectores, sin gamification tóxico)
   - Revisarla / ampliarla

3. **Mascota**
   - Incorporarla en este rebrand (brecha alta del backlog)
   - Diferirla a fase posterior

4. **Alcance**
   - In-app únicamente (tokens, theme, assets)
   - Incluir marketing (Play Store screenshots, feature graphic 1024×500)

### Lo que se debe preservar (no negociable)

- **7 principios filosóficos** son la brújula — cualquier dirección visual debe respetarlos.
- **Audiencia no-lectora** → visual-first sigue siendo regla.
- **Shapes redondeadas** → no volver a M3 default (más cuadrado = menos amigable).
- **`bodyLarge` a 18sp** → no bajar.

### Lo que tiene espacio para evolucionar

- **Paleta canónica** — puede cambiar completamente; los slots semánticos (primary/secondary/tertiary) son los que importa preservar.
- **Tipografía** — Fredoka/Nunito son sólidas pero reemplazables si la nueva dirección lo justifica.
- **Mascota** — territorio abierto (brecha alta).
- **Gradientes PlayMode** — son brecha media, oportunidad natural de armonizar.
- **Dark theme** — pendiente, oportunidad de definirlo en este rebrand.

---

# ANEXOS

## A.1 Referencias de archivos clave

| Aspecto | Archivo | Líneas |
|---|---|---|
| Paleta canónica | `feature/common/.../theme/Color.kt` | 55–59 |
| Theme Material 3 | `feature/common/.../theme/Color.kt` | 12–41 |
| Colores custom | `feature/common/.../theme/CrayonColors.kt` | — |
| Tipografía | `feature/common/.../theme/Type.kt` | 28–143 |
| Shapes | `feature/common/.../theme/Shape.kt` | 10–58 |
| Animaciones | `feature/common/.../theme/Animations.kt` | — |
| Paleta dibujo (91) | `feature/common/.../utils/ColorPalette.kt` | 57–196 |
| Ícono app | `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` | — |
| Ícono lápices | `app/src/main/res/drawable/ic_pencils.xml` | 1–75 |
| Filosofía marca | `docs/BRANDING.md` | 312 líneas |
| Design tokens | `docs/DESIGN_TOKENS.md` | 448 líneas |
| UI design system | `docs/UI_DESIGN_SYSTEM.md` | 363 líneas |
| Roadmap producto | `docs/ROADMAP.md` | 9–19 |

## A.2 Brechas conocidas de marca (backlog)

`docs/BRANDING.md:292-299`

| Prioridad | Item | Fase |
|---|---|---|
| 🔴 Alta | Definir mascota canónica (Lottie) — personaje recurrente | Phase 1–2 |
| 🟡 Media | Alinear gradientes PlayMode con paleta canónica | Phase 4 |
| 🟢 Baja | Tema dark — esquema completo | Future |
| 🟢 Baja | Exportar design tokens (JSON) Figma↔código | Future |

## A.3 Paleta de marketing (Play Store screenshots)

Ubicación: `marketing/play-screenshots/`

### Tema default (canónico)

- Fondo blanco puro `#FFFFFF`
- Captions: fondo `crayon_blue` `#4F86D2`, texto blanco bold 48–60pt
- Decoraciones: trazos crayón verde arriba + rojo abajo + dots en 4 colores
- Feature graphic 1024×500: wordmark "Crayón" hand-drawn + trío crayones con textura

### Temas estacionales

| Tema | Paleta | Contexto |
|---|---|---|
| `default` | Beige + verde oliva | Base canónica |
| `christmas` | Rojos cálidos + verdes oscuros | Navidad |
| `three-kings` | Dorados + púrpuras | Reyes |
| `spring` | Pasteles + verdes claros | Primavera |

**Restricción**: cada tema respeta la promesa de marca — nunca "Black Friday", nunca banners de descuento.

---

*Fin del documento.*
