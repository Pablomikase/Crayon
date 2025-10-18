# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Crayon is an Android drawing/painting application built with Jetpack Compose. The app allows users to create drawings using various tools (pencil, eraser, etc.) and manage their artwork through a gallery interface.

## Build System

The project uses Gradle with Kotlin DSL and custom convention plugins for configuration management.

### Common Commands

```bash
# Build the project
./gradlew build

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Run a specific test class
./gradlew test --tests "com.pdaa.crayon.canvas.EditorViewModelTest"

# Run instrumented test for specific class
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.pdaa.crayon.ui.DashboardInstrumentedTest

# Generate code coverage report (includes both unit and instrumented tests)
./gradlew jacocoTestReport

# Clean build
./gradlew clean

# Install debug APK
./gradlew installDebug
```

### Build Configuration

- **minSdk**: 24
- **targetSdk**: 36
- **compileSdk**: 36
- **JVM Target**: 11

## Architecture

### Multi-Module Structure

The project follows a modularized architecture with clear separation of concerns:

```
app/                          # Main application module
├── canvas/                   # Drawing canvas implementation
├── database/                 # Room database and repositories
└── utils/                    # Utility functions and constants

feature/
├── dashboard/                # Dashboard UI feature module
└── common/                   # Shared UI components

domain/
├── painting/                 # Painting domain entities and data sources
└── drawing/                  # Drawing domain entities and data sources

build-logic/convention/       # Custom Gradle convention plugins
```

### Convention Plugins

Located in `build-logic/convention/src/main/java/`, these plugins standardize module configuration:

- `AndroidApplicationConventionPlugin` - Base app configuration
- `AndroidApplicationComposeConventionPlugin` - App with Compose setup
- `AndroidLibraryConventionPlugin` - Base library configuration
- `AndroidLibraryComposeConventionPlugin` - Library with Compose
- `AndroidFeatureConventionPlugin` - Feature module configuration
- `JvmRetrofitConventionPlugin` - Retrofit/networking setup

### Dependency Injection

The app uses **Koin** for dependency injection. The main module configuration is in `CrayonApp.kt:21-43`, which sets up:

- Database DAO
- Repository implementations for drawings and paintings
- ViewModels (EditorViewModel, DashboardViewModel)

**Important**: There's a naming inconsistency in the DI setup where `PaintingLocalRepository` implements `DrawingLocalDataSource` and vice versa. This appears to be intentional based on the domain separation but can be confusing when navigating the code.

### Data Layer

- **Database**: Room database defined in `CrayonDataBase.kt`
- **Repositories**:
  - `PaintingLocalRepository` - Handles painting persistence
  - `DrawingLocalRepositoryImpl` - Handles drawing data
- **Data Sources**:
  - Domain modules define interfaces (`PaintingDataSource`, `DrawingLocalDataSource`)
  - App module provides implementations

### UI Layer

- **Architecture Pattern**: MVVM with Jetpack Compose
- **Navigation**: Single Activity Architecture with Jetpack Compose Navigation
  - `MainActivity` - Single activity hosting all screens
  - Navigation graph with two main destinations:
    - `dashboard` - Main screen with drawings and paintings gallery
    - `canvas/{drawingIndex}` - Canvas editor screen with navigation arguments
- **Key ViewModels**:
  - `EditorViewModel` - Manages canvas drawing state and tool selection
  - `DashboardViewModel` - Manages painting/drawing gallery and navigation

### Key Features

1. **Canvas Editor** (`CanvasScreen` + `EditorViewModel`):
   - Drawing tools (pencil, eraser)
   - Color selection with palette and picker
   - Undo/redo functionality
   - Screenshot capture and saving
   - Composable screen with navigation support

2. **Dashboard** (feature/dashboard):
   - Two-tab interface: Drawings (templates) and Paintings (saved artwork)
   - Bottom navigation
   - Floating action button for creating new drawings

## Testing

The project includes both unit and instrumented tests:

- **Unit tests**: Located in `app/src/test/` and module-specific `src/test/` directories
- **Instrumented tests**: Located in `app/src/androidTest/` and module-specific `src/androidTest/` directories
- **Test Orchestrator**: Configured for isolated test execution
- **Coverage**: JaCoCo configured to generate combined unit + instrumented test coverage

Test dependencies include:
- JUnit, Mockito, MockK for unit testing
- Espresso, Compose UI Test for instrumented testing
- Turbine for Flow testing
- Kotlinx Coroutines Test for coroutine testing

## Key Technologies

- **UI Framework**: Jetpack Compose with Material3
- **Database**: Room
- **DI**: Koin
- **Image Loading**: Glide
- **Analytics**: Firebase Analytics & Crashlytics
- **Animations**: Lottie
- **Persistence**: DataStore (Preferences)

## Development Notes

### Module Dependencies

Feature modules depend on domain modules. The app module depends on all feature and domain modules. Keep dependencies unidirectional to maintain clean architecture.

### Adding New Features

When creating new feature modules, use the `pdaa.android.feature` convention plugin which includes:
- Compose setup
- Common dependencies (Koin, Navigation, Material3)
- Test dependencies

### Working with Canvas

The canvas system uses a custom `EditorObject` structure to represent drawing paths. Each drawn path contains:
- Path geometry
- Color
- Stroke width
- Bounding box (Rect)

State management is handled through `EditorState` with immutable updates via Kotlin `copy()`.
