# Development Guide

This document provides guidelines and best practices for developing features in Crayon.

## Table of Contents

1. [Adding a New Feature Module](#adding-a-new-feature-module)
2. [Firebase Analytics](#firebase-analytics)
3. [Code Quality Guidelines](#code-quality-guidelines)
4. [Common Pitfalls](#common-pitfalls-to-avoid)

---

## Adding a New Feature Module

Follow these steps to add a new feature module to the project.

### Step 1: Create Module Structure

```
feature/
└── myfeature/
    ├── build.gradle.kts
    ├── src/
    │   ├── main/
    │   │   ├── AndroidManifest.xml
    │   │   └── java/com/pdaa/crayon/myfeature/
    │   └── test/
    ```

### Step 2: Configure build.gradle.kts

```kotlin
plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.myfeature"
}

dependencies {
    // Domain dependencies
    implementation(project(":domain:mydomain"))
}
```

### Step 3: Add to settings.gradle.kts

```kotlin
include(":feature:myfeature")
```

### Step 4: Add to App Dependencies

In `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":feature:myfeature"))
}
```

### Step 5: Add to Navigation Graph

In `MainActivity.kt`:

```kotlin
composable("myfeature") {
    MyFeatureScreen(
        onNavigateBack = { navController.popBackStack() }
    )
}
```

### Step 6: Add Firebase Analytics Events

**⚠️ IMPORTANT**: When adding new functionality, **ALWAYS** add Firebase Analytics events.

See [Firebase Analytics](#firebase-analytics) section below.

---

## Firebase Analytics

### Why Track Analytics?

Analytics help understand:
- Which features users love
- Where users encounter errors
- How users navigate through the app
- Popular drawings, colors, and tools

### Event Naming Conventions

**Rules**:
- Use `snake_case`
- Maximum 40 characters
- Descriptive and concise
- Prefix with feature name for clarity

**Examples**:

```kotlin
// ✅ GOOD
FirebaseAnalytics.logEvent("drawing_saved") {
    param("drawing_type", drawingType)
    param("stroke_count", strokeCount)
}

FirebaseAnalytics.logEvent("tool_selected") {
    param("tool_type", "pencil")
}

FirebaseAnalytics.logEvent("color_selected") {
    param("color_hex", "#FF5733")
    param("palette_name", "basic")
}

// ❌ BAD
FirebaseAnalytics.logEvent("click") { /* ... */ }
FirebaseAnalytics.logEvent("btn1") { /* ... */ }
```

### What to Track

Add events for:
- ✅ Important user actions (save, share, delete)
- ✅ Tool/option selections
- ✅ Screen navigation
- ✅ Errors and exceptions
- ✅ Multi-step flow completions

### Example in ViewModel

```kotlin
class EditorViewModel(
    private val drawingDataSource: DrawingLocalDataSource,
    private val analytics: AnalyticsManager
) : ViewModel() {

    fun savePainting() {
        viewModelScope.launch {
            try {
                drawingDataSource.savePainting(currentPainting)

                // ✅ Track success
                analytics.logEvent("drawing_saved") {
                    param("drawing_type", currentDrawing.type)
                    param("stroke_count", editorState.value.objects.size.toLong())
                }

                _uiState.value = UiState.Success
            } catch (e: Exception) {
                // ✅ Track error
                analytics.logEvent("drawing_save_failed") {
                    param("error_type", e::class.simpleName ?: "unknown")
                }

                _uiState.value = UiState.Error(e.message)
            }
        }
    }
}
```

### Implemented Events

The following events are currently tracked:

**Color Selection**:
```kotlin
analytics.logEvent("color_selected") {
    param("color_hex", "#FF5733")       // Color in hex format
    param("palette_name", "basic")      // Palette: basic, pastels, earth_tones, bright, grayscale
}
```

**Brush Thickness**:
```kotlin
analytics.logEvent("brush_thickness_changed") {
    param("thickness", 25.0)  // Range: 10.0 to 75.0
}
```

**Drawing Selection** (tracked from multiple screens):
```kotlin
analytics.logEvent("drawing_selected") {
    param("drawing_name", "Horse")
    param("drawing_id", "animals_horse")
    param("source", "local")                    // "local" or "remote"
    param("screen_context", "catalog")          // "catalog", "home_new_drawings", "home_suggestions"
}
```

### Testing Analytics

Enable DebugView to see events in real-time:

```bash
adb shell setprop debug.firebase.analytics.app com.pdaa.crayon
```

Then open Firebase Console → Analytics → DebugView

### Analyzing Events in Firebase Console

1. **Firebase Console → Analytics → Events**
2. Select event (e.g., `color_selected`)
3. View parameter distributions:
   - **Favorite colors**: `color_hex` values
   - **Most used palettes**: `palette_name` distribution
   - **Popular drawings**: `drawing_id` + `drawing_name` top values
   - **Entry points**: `screen_context` (for `drawing_selected`)

### Advanced Analysis with BigQuery

```sql
-- Top 10 most selected drawings (all screens)
SELECT
  event_params.value.string_value as drawing_name,
  COUNT(*) as selection_count
FROM `project.analytics.events_*`
WHERE event_name = 'drawing_selected'
GROUP BY drawing_name
ORDER BY selection_count DESC
LIMIT 10
```

---

## Code Quality Guidelines

### Dependency and Import Management

**IMPORTANT**: Always verify and clean up unused dependencies and imports.

**Before committing**:
1. ✅ Remove all unused imports from Kotlin files
2. ✅ Verify all imported classes are actually used
3. ✅ Check module dependencies in `build.gradle.kts` are necessary
4. ✅ Use IDE's "Optimize Imports" feature regularly
5. ✅ Remove commented-out imports

**Examples**:

```kotlin
// ❌ BAD - Unused imports
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.Flow

@Composable
fun MyScreen() {
    Text("Hello") // Only Text is used
}

// ✅ GOOD - Only necessary imports
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun MyScreen() {
    Text("Hello")
}
```

**Module Dependencies**:
- Only add dependencies actively used in the module
- If removing code, check if dependencies can be removed
- Prefer `implementation` over `api` unless exposing transitive dependencies

---

### Fully Qualified Names vs Imports

**IMPORTANT**: Always use `import` statements instead of fully qualified package names.

```kotlin
// ❌ BAD - Using fully qualified names
fun logMessage() {
    android.util.Log.d("Tag", "Message")
}

val size = androidx.compose.ui.geometry.Size(100f, 100f)

// ✅ GOOD - Using imports
import android.util.Log
import androidx.compose.ui.geometry.Size

fun logMessage() {
    Log.d("Tag", "Message")
}

val size = Size(100f, 100f)
```

**Why?**
- Improves code readability
- Reduces visual clutter
- Makes refactoring easier
- Follows Kotlin/Android conventions

---

### Logging Best Practices

**Use Timber for logging** instead of Android's built-in `Log` class:

```kotlin
// ❌ BAD - Using android.util.Log
import android.util.Log

Log.d("MyTag", "Debug message")
Log.e("MyTag", "Error message", exception)

// ✅ GOOD - Using Timber
import timber.log.Timber

Timber.d("Debug message")
Timber.e(exception, "Error message")
```

**Timber advantages**:
- Automatic tagging based on calling class
- No-op in release builds (when not planted)
- Easier to add custom logging behavior
- Prevents crashes from null messages
- Better integration with crash reporting tools

**Note**: Timber must be initialized in the Application class:

```kotlin
class CrayonApp : Application() {
    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
```

---

### MagnifierView and Remote SVG Handling

**Location**: `feature/paintingcanvas/src/main/java/com/pdaa/crayon/paintingcanvas/magnifier/MagnifierView.kt`

The MagnifierView displays a 2x zoomed view of the drawing canvas, showing both user strokes and SVG templates (local or remote).

**Critical Implementation Detail - AsyncImagePainter with SVGs**:

When using `rememberAsyncImagePainter` to load SVG files, you **MUST** specify an explicit size in the `ImageRequest`, otherwise Coil cannot determine what dimensions to use for decoding the vector graphic and the painter will remain stuck in `Loading` state indefinitely.

```kotlin
// ❌ BAD - AsyncImagePainter will never finish loading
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

**Why this happens**:
- SVGs are vector graphics with no inherent pixel dimensions
- Coil needs to know what size to rasterize the SVG to
- `AsyncImage` composable handles this automatically via its size constraints
- `rememberAsyncImagePainter` requires manual size specification

**Additional considerations**:
- Use `androidx.compose.runtime.key()` to force Canvas recomposition when async images load
- Handle `Size.Unspecified` and NaN values with `.takeIf { it.isFinite() && it > 0f }`
- Each rendering layer (user strokes, SVG, brush indicator) should use independent `save()`/`restore()` pairs to avoid transformation accumulation

---

## Common Pitfalls to Avoid

1. ❌ Don't use `var` in data classes - use `val` and `copy()`
2. ❌ Don't depend on concrete implementations - use interfaces
3. ❌ Don't put business logic in Composables - use ViewModels
4. ❌ Don't access Room database on main thread
5. ❌ Don't create circular module dependencies
6. ❌ Don't mix Spanish and English in code/comments
7. ❌ Don't leave unused imports in files - clean them up
8. ❌ Don't use `rememberSaveable` with non-serializable objects - use primitive types or enums

---

## Git Workflow (Future)

### Branch Naming

```
feature/short-description
bugfix/issue-number-description
refactor/component-name
```

### Commit Messages

Follow conventional commits:

```
feat: Add dark mode toggle to settings
fix: Resolve crash when saving empty drawing
refactor: Extract color palette to shared component
docs: Update Firebase Analytics guide
test: Add unit tests for EditorViewModel
```

### Pull Request Checklist

Before creating a PR:
- [ ] All tests pass (`./gradlew test`)
- [ ] Code coverage meets targets
- [ ] Unused imports removed
- [ ] Firebase Analytics events added
- [ ] README.md updated (if new module)
- [ ] CHANGELOG.md updated

---

## Resources

- **Architecture Guide**: [ARCHITECTURE.md](ARCHITECTURE.md)
- **Compose Guidelines**: [UI_DESIGN_SYSTEM.md](UI_DESIGN_SYSTEM.md)
- **Testing**: [TESTING.md](TESTING.md)
- **Koin Documentation**: https://insert-koin.io/
- **Room Documentation**: https://developer.android.com/training/data-storage/room
- **Material3 Design**: https://m3.material.io/