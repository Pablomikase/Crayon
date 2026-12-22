# Feature: Common

This module contains shared UI components, Material 3 theme system, and utilities used across all feature modules.

## Purpose

Provides:
- Material 3 Expressive theme implementation
- Shared UI components
- Analytics wrapper (Firebase Analytics)
- Common utilities and constants

## Architecture

This is a **feature module** that all other features depend on:
- Contains theme definition (Color, Typography, Shape)
- Provides reusable UI components
- Wraps Firebase Analytics for consistent event tracking
- Shared utilities like AspectRatioConstants

## Key Files

### Theme System

| File | Purpose |
|------|---------|
| `theme/Theme.kt` | CrayonTheme composable provider |
| `theme/Color.kt` | Color scheme (light/dark/dynamic) |
| `theme/Type.kt` | Typography scale (13 styles) |
| `theme/Shape.kt` | Shape system (Material3 + custom) |

### Analytics

| File | Purpose |
|------|---------|
| `analytics/AnalyticsManager.kt` | Firebase Analytics wrapper |

### Utilities

| File | Purpose |
|------|---------|
| `utils/AspectRatioConstants.kt` | Consistent aspect ratios for drawings/paintings |
| `utils/CategoryCovers.kt` | Single source of truth for category identity: bundled cover per category (animals today), `null` for downloaded categories |

### Components

| File | Purpose |
|------|---------|
| `components/CategoryCover.kt` | Category cover: bundled catalog drawing, else the remote manifest icon, else empty (the name carries identity). Never an emoji |
| `components/StateIcon.kt` | Large decorative icon for empty, error and placeholder states. Replaces emoji glyphs |

## Theme Implementation

### CrayonTheme Provider

**Location**: `theme/Theme.kt`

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

**Features**:
- Dynamic color support (Material You on Android 12+)
- Light/Dark theme
- Edge-to-edge window insets
- Material3 1.5.0-alpha10

### Typography

**Location**: `theme/Type.kt`

13 semantic typography styles:
- **Display**: Large (57sp), Medium (45sp), Small (36sp)
- **Headline**: Large (32sp), Medium (28sp), Small (24sp)
- **Title**: Large (22sp), Medium (16sp), Small (14sp)
- **Body**: Large (16sp), Medium (14sp), Small (12sp)
- **Label**: Large (14sp), Medium (12sp), Small (11sp)

**Usage**:
```kotlin
Text(
    text = "Welcome",
    style = MaterialTheme.typography.headlineLarge
)
```

### Shapes

**Location**: `theme/Shape.kt`

**Material3 standard shapes**:
- extraSmall: 4dp
- small: 8dp
- medium: 12dp
- large: 16dp
- extraLarge: 28dp

**Crayon custom shapes**:
```kotlin
object CrayonShapes {
    val canvasContainer = RoundedCornerShape(16.dp)
    val toolButton = RoundedCornerShape(12.dp)
    val colorPicker = RoundedCornerShape(24.dp)
    val paintingCard = RoundedCornerShape(20.dp)
    val categoryHeader = RoundedCornerShape(16.dp)
    val successOverlay = RoundedCornerShape(24.dp)
    val errorMessage = RoundedCornerShape(16.dp)
}
```

### Color Scheme

**Location**: `theme/Color.kt`

Supports:
- Light theme (blue primaries, gold secondaries)
- Dark theme (light blue primaries, yellow secondaries)
- Dynamic color (Material You)

**Tokens**:
- `primary` / `onPrimary`
- `secondary` / `onSecondary`
- `tertiary` / `onTertiary`
- `error` / `onError`
- `surface` / `onSurface`
- `background` / `onBackground`

## Analytics Manager

**Location**: `analytics/AnalyticsManager.kt`

Wraps Firebase Analytics for consistent event tracking:

```kotlin
class AnalyticsManager(context: Context) {
    private val firebaseAnalytics = FirebaseAnalytics.getInstance(context)

    fun logEvent(name: String, params: Map<String, Any> = emptyMap()) {
        firebaseAnalytics.logEvent(name, Bundle().apply {
            params.forEach { (key, value) ->
                when (value) {
                    is String -> putString(key, value)
                    is Long -> putLong(key, value)
                    is Double -> putDouble(key, value)
                    // ...
                }
            }
        })
    }
}
```

**Usage in ViewModels**:
```kotlin
analytics.logEvent("drawing_saved") {
    param("drawing_type", "cat")
    param("stroke_count", 50L)
}
```

## Dependencies

**Project Modules**:
- None (this is the base feature module)

**External Libraries**:
- Jetpack Compose
- Material3 1.5.0-alpha10
- Firebase Analytics
- Compose Navigation (provided to other features)
- Koin (provided to other features)

## Usage in Other Features

All feature modules depend on `:feature:common`:

```kotlin
// feature/myfeature/build.gradle.kts
plugins {
    id("pdaa.android.feature")  // Automatically adds :feature:common dependency
}
```

## Testing

Unit tests for theme components:

```kotlin
@Test
fun `CrayonTheme provides Material3 color scheme`() {
    composeTestRule.setContent {
        CrayonTheme {
            val colorScheme = MaterialTheme.colorScheme
            assertNotNull(colorScheme.primary)
        }
    }
}
```

## See Also

- [/docs/UI_DESIGN_SYSTEM.md](../../docs/UI_DESIGN_SYSTEM.md) - Complete design system guide
- [/docs/DEVELOPMENT_GUIDE.md](../../docs/DEVELOPMENT_GUIDE.md) - Firebase Analytics guidelines
- [/docs/MODULES.md](../../docs/MODULES.md) - Module overview