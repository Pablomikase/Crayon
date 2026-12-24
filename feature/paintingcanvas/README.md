# Feature: Painting Canvas

This module contains the drawing canvas for creating and editing artwork.

## Purpose

Provides the core drawing experience:
- Interactive canvas for creating drawings
- Multiple drawing tools (pencil, eraser, etc.)
- Color palette selection
- Brush thickness adjustment
- Magnifier view (2x zoom)
- Visual feedback (success/error animations)
- Save and undo/redo functionality

## Key Files

### Screens & Composables

| File | Purpose |
|------|---------|
| `CanvasScreen.kt` | Main canvas screen wrapper |
| `DrawingDesk.kt` | Canvas composable with drawing area |
| `EditorViewModel.kt` | Canvas state and business logic |

### Data Models

| File | Purpose |
|------|---------|
| `data/EditorState.kt` | Immutable canvas state |
| `data/EditorEvent.kt` | User interaction events |
| `data/EditorObject.kt` | Drawing path representation |
| `data/EditorTool.kt` | Tool configurations (pencil, eraser) |

### Components

| Directory | Purpose |
|-----------|---------|
| `paintcreator/` | Drawing tool components (toolbar, save button) |
| `colorPalete/` | Color palette selector |
| `magnifier/` | 2x zoom view (MagnifierView.kt) |
| `brush/` | Thickness curve (`BrushThickness`) and stroke smoothing (`StrokeSmoother`) |

## Architecture

### State Management

The canvas uses **immutable state** with the `copy()` pattern:

```kotlin
data class EditorState(
    val objects: List<EditorObject> = emptyList(),
    val selectedTool: EditorTool = EditorTool.Pencil,
    val selectedColor: Color = Color.Black,
    val strokeWidth: Float = 10f,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false
)
```

**All state updates** use `copy()`:
```kotlin
_editorState.value = _editorState.value.copy(
    selectedColor = newColor,
    objects = updatedObjects
)
```

### Event Handling

```kotlin
sealed class EditorEvent {
    data class ToolSelected(val tool: EditorTool) : EditorEvent()
    data class ColorSelected(val color: Color) : EditorEvent()
    data class StrokeWidthChanged(val width: Float) : EditorEvent()
    data object Undo : EditorEvent()
    data object Redo : EditorEvent()
    data object Save : EditorEvent()
}
```

**Usage**:
```kotlin
viewModel.onEvent(EditorEvent.ColorSelected(Color.Red))
```

## Drawing Tools

### Available Tools

| Tool | EditorTool | Behavior |
|------|-----------|----------|
| Pencil | `EditorTool.Pencil` | Draw colored strokes |
| Eraser | `EditorTool.Eraser` | Erase parts of drawing |

### Color Palettes

**Location**: `colorPalete/ColorPalette.kt`

- **BASIC** (18 colors): Primary colors
- **PASTELS** (20 colors): Soft tones
- **EARTH_TONES** (18 colors): Browns and natural greens
- **BRIGHT** (20 colors): Saturated vivid colors
- **GRAYSCALE** (15 colors): Full gray spectrum

### Brush Thickness and Strokes

**Location**: `brush/BrushThickness.kt`, `brush/StrokeSmoother.kt`

- **Unit**: thickness is a **fraction of the canvas width** (`BrushConfiguration.thickness`),
  not pixels, so a stroke covers the same share of the drawing on every device.
  Renderers convert with `BrushThickness.toPixels(thickness, canvasWidth)`: the canvas,
  the magnifier (strokes and brush indicator) and the PNG export.
- **Range**: `BrushThickness.MIN` (0.6%) to `BrushThickness.MAX` (8%), default
  `BrushThickness.DEFAULT` (2.2%).
- **Slider**: `ThicknessPreviewPill` works in slider position (0..1) and maps it
  exponentially (`fromSliderPosition` / `toSliderPosition`), so the thin end gets about
  half of the travel.
- **Strokes**: every touch sample is used, including the ones the system batches between
  frames (`MotionEvent` history), and joined with midpoint quadratic curves for smooth
  thin lines. The path is invalidated once per event, not per sample.

## MagnifierView and SVG Handling

**Location**: `magnifier/MagnifierView.kt`

The MagnifierView displays a **2x zoomed view** of the canvas, showing both user strokes and SVG templates (local or remote).

### Critical: AsyncImagePainter with SVGs

When using `rememberAsyncImagePainter` to load SVG files, you **MUST** specify an explicit size in the `ImageRequest`:

```kotlin
// ❌ BAD - Will never finish loading
val painter = rememberAsyncImagePainter(
    model = ImageRequest.Builder(context)
        .data(File(svgPath))
        .decoderFactory(SvgDecoder.Factory())
        .build()
)

// ✅ GOOD - Explicit size allows SVG decoding
val painter = rememberAsyncImagePainter(
    model = ImageRequest.Builder(context)
        .data(File(svgPath))
        .decoderFactory(SvgDecoder.Factory())
        .size(
            width = canvasBounds.width.toInt(),
            height = canvasBounds.height.toInt()
        )
        .build()
)
```

**Why?**
- SVGs are vector graphics with no inherent pixel dimensions
- Coil needs explicit size to rasterize the SVG
- `AsyncImage` handles this automatically, `rememberAsyncImagePainter` requires manual size

**Additional Considerations**:
- Use `androidx.compose.runtime.key()` to force Canvas recomposition when async images load
- Handle `Size.Unspecified` and NaN values with `.takeIf { it.isFinite() && it > 0f }`
- Each rendering layer should use independent `save()`/`restore()` pairs

## Visual Feedback Patterns

### Success Feedback (Saving)

**Implementation**: `paintcreator/SavePaintButton.kt`, `DrawingDesk.kt`

1. **Lottie Animation Overlay**
   - Full-screen semi-transparent overlay (30% black)
   - Centered celebration animation (300dp)
   - Auto-dismisses after 2.5 seconds
   - Blocks interaction during animation

2. **Button Animation**
   - Scale spring animation (MediumBouncy)
   - Color transition: Gray → Processing (orange) → Success (green)
   - Icon change: Save → Check
   - 360° rotation on success

**Example**:
```kotlin
Box(
    modifier = Modifier
        .scale(buttonScale)
        .rotate(rotationDegrees)
        .background(buttonColor, shape = CircleShape)
) {
    Icon(
        imageVector = if (isSaved) Icons.Default.Check else Icons.Default.Save,
        contentDescription = "Save"
    )
}
```

### Error Feedback

1. **Emoji-First Message**
   - Large emoji (32sp): 😢 or 😕
   - Minimal text: "Oops!"
   - Bright error container color
   - Top-center position
   - Auto-dismisses after 3 seconds

### Button States

| State | Appearance |
|-------|------------|
| Default | Gray, standard size |
| Pressed | Slightly smaller (0.9x scale) |
| Processing | Orange/amber, pulsing/rotating |
| Success | Green, larger (1.3x), checkmark |
| Disabled | Reduced opacity |

## Navigation

**Route**: `canvas/{drawingIndex}`

**Parameters**:
- `drawingIndex: Int` - Index of drawing in the list

**Navigation from Dashboard**:
```kotlin
navController.navigate("canvas/${selectedDrawingIndex.intValue}")
```

**Navigation back**:
```kotlin
CanvasScreen(
    drawing = drawing,
    onNavigateBack = { navController.popBackStack() }
)
```

## Dependencies

**Project Modules**:
- `:feature:common` - Theme, shared components
- `:domain:drawing` - Drawing entities
- `:domain:painting` - Painting entities

**External Libraries**:
- Jetpack Compose
- Coil (for SVG loading)
- Lottie (for animations)
- Koin (DI)

## Testing

Unit tests for EditorViewModel:

```kotlin
@Test
fun `when color selected, state updates with new color`() = runTest {
    // Arrange
    val viewModel = EditorViewModel(mockDataSource, mockAnalytics)
    val expectedColor = Color.Red

    // Act
    viewModel.onEvent(EditorEvent.ColorSelected(expectedColor))

    // Assert
    assertEquals(expectedColor, viewModel.editorState.value.selectedColor)
}
```

## Analytics Events

Tracked events:
- `color_selected` - When user selects a color
- `brush_thickness_changed` - When user releases the thickness slider (`position`: 0 thinnest .. 1 thickest)
- `drawing_saved` - When user saves the drawing
- `drawing_save_failed` - When save fails

## See Also

- [/docs/UI_DESIGN_SYSTEM.md](../../docs/UI_DESIGN_SYSTEM.md) - Visual feedback patterns
- [/docs/NAVIGATION_AND_STATE.md](../../docs/NAVIGATION_AND_STATE.md) - State management
- [domain/drawing/README.md](../../domain/drawing/README.md) - Drawing entities
- [feature/common/README.md](../common/README.md) - Shared theme