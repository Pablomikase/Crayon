# Build System

This document describes the Gradle build configuration and convention plugins used in Crayon.

## Overview

The project uses **Gradle with Kotlin DSL** and **custom convention plugins** for standardized configuration across modules.

---

## Common Commands

### Building

```bash
# Build the project
./gradlew build

# Clean build
./gradlew clean

# Install debug APK
./gradlew installDebug

# Assemble debug APK (without installing)
./gradlew assembleDebug
```

### Testing

```bash
# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Run a specific test class
./gradlew test --tests "com.pdaa.crayon.paintingcanvas.EditorViewModelTest"

# Run instrumented test for specific class
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.pdaa.crayon.ui.DashboardInstrumentedTest

# Generate code coverage report (includes both unit and instrumented tests)
./gradlew jacocoTestReport
```

**Coverage Report Location**: `app/build/reports/jacoco/jacocoTestReport/html/index.html`

### Code Quality

```bash
# Check formatting (fails if code is not formatted)
./gradlew spotlessCheck

# Auto-fix formatting
./gradlew spotlessApply

# Run static analysis (Detekt)
./gradlew detekt

# Generate Detekt baseline for existing issues
./gradlew detektBaseline

# Run all quality checks combined
./gradlew codeQuality
```

**Detekt config**: `config/detekt/detekt.yml`
**Detekt baselines**: `<module>/detekt-baseline.xml` (per module)
**Detekt reports**: `<module>/build/reports/detekt/`

### Troubleshooting

```bash
# Stop Gradle daemon (if build issues persist)
./gradlew --stop

# Build without daemon (for memory issues)
./gradlew build --no-daemon -Dorg.gradle.jvmargs="-Xmx1024m"

# Check Java version
java -version
```

---

## Convention Plugins

Located in `build-logic/convention/`, these plugins standardize module configuration across the project.

### Available Plugins

| Plugin ID | Purpose | Use Case | Key Dependencies |
|-----------|---------|----------|------------------|
| `pdaa.android.application` | Base Android app | Application module | Android AGP |
| `pdaa.android.application.compose` | App + Compose | Main app with UI | Compose BOM |
| `pdaa.android.library` | Android library | Reusable Android modules | Android AGP |
| `pdaa.android.library.compose` | Library + Compose | UI libraries | Compose BOM |
| `pdaa.android.feature` | Feature module | Feature modules (includes Compose + Navigation) | Navigation, Koin |
| `pdaa.jvm.retrofit` | Retrofit setup | Network modules | Retrofit, Moshi |

**See also**: [build-logic/README.md](../build-logic/README.md) for plugin implementation details

### Plugin Structure Example

```kotlin
// build-logic/convention/src/main/java/AndroidFeatureConventionPlugin.kt
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("pdaa.android.library.compose")

            dependencies {
                add("implementation", project(":feature:common"))
                add("implementation", libs.findLibrary("androidx.navigation.compose").get())
                // ... more feature dependencies
            }
        }
    }
}
```

**Key Characteristics**:
- Each plugin applies base plugins and configures common settings
- Reduces build.gradle.kts boilerplate
- Ensures consistency across modules
- Centralizes dependency versions

---

## How to Use Convention Plugins

### In a Feature Module

```kotlin
// feature/myfeature/build.gradle.kts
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

**What `pdaa.android.feature` provides**:
- Android library plugin
- Jetpack Compose setup
- Compose Navigation dependency
- Koin dependency injection
- Dependency on `:feature:common`

### In a Domain Module

```kotlin
// domain/mydomain/build.gradle.kts
plugins {
    id("pdaa.jvm.library")
}

dependencies {
    // Pure Kotlin dependencies only
}
```

**What `pdaa.jvm.library` provides**:
- Pure Kotlin plugin (no Android)
- JVM target configuration
- Coroutines support

---

## Creating a New Convention Plugin

### Step 1: Create Plugin File

Create a new file in `build-logic/convention/src/main/java/`:

```kotlin
// MyCustomConventionPlugin.kt
import org.gradle.api.Plugin
import org.gradle.api.Project

class MyCustomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            // Apply base plugins
            pluginManager.apply("pdaa.android.library")

            // Configure extensions
            extensions.configure<AndroidExtension> {
                // Android configuration
            }

            // Add dependencies
            dependencies {
                add("implementation", libs.findLibrary("my-library").get())
            }
        }
    }
}
```

### Step 2: Register Plugin

Add the plugin to `build-logic/convention/build.gradle.kts`:

```kotlin
gradlePlugin {
    plugins {
        register("myCustom") {
            id = "pdaa.android.mycustom"
            implementationClass = "MyCustomConventionPlugin"
        }
    }
}
```

### Step 3: Use Plugin

Apply in module's `build.gradle.kts`:

```kotlin
plugins {
    id("pdaa.android.mycustom")
}
```

---

## Dependency Management

### Version Catalog (`gradle/libs.versions.toml`)

All dependency versions are centralized in the version catalog:

```toml
[versions]
kotlin = "2.1.0"
compose = "1.8.0-alpha08"
material3 = "1.5.0-alpha10"
koin = "4.0.1"
room = "2.6.1"

[libraries]
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "compose" }
androidx-material3 = { group = "androidx.compose.material3", name = "material3", version.ref = "material3" }
koin-android = { group = "io.insert-koin", name = "koin-android", version.ref = "koin" }
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
```

### Accessing Dependencies in Plugins

```kotlin
// In convention plugin
dependencies {
    add("implementation", libs.findLibrary("androidx.material3").get())
}
```

### Accessing Dependencies in Modules

```kotlin
// In module build.gradle.kts
dependencies {
    implementation(libs.androidx.material3)
}
```

---

## Build Configuration

### Compile SDK & Target SDK

All modules use:
- **compileSdk**: 35
- **minSdk**: 24 (Android 7.0 Nougat)
- **targetSdk**: 35 (Android 15)

### Kotlin Compiler Options

```kotlin
composeOptions {
    kotlinCompilerExtensionVersion = libs.versions.compose.compiler.get()
}

kotlinOptions {
    jvmTarget = "17"
}
```

### ProGuard / R8

Release builds use R8 for code shrinking and obfuscation:

```kotlin
buildTypes {
    release {
        isMinifyEnabled = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}
```

---

## Troubleshooting Common Issues

### Build Fails with "Cannot resolve library"

**Solution**: Sync Gradle files
```bash
./gradlew --refresh-dependencies
```

### Build Fails with Out of Memory

**Solution**: Increase Gradle heap size in `gradle.properties`
```properties
org.gradle.jvmargs=-Xmx2048m -XX:MaxMetaspaceSize=512m
```

### Convention Plugin Not Found

**Solution**: Rebuild build-logic module
```bash
./gradlew :build-logic:convention:build
```

### Compose Compiler Version Mismatch

**Solution**: Ensure Kotlin version is compatible with Compose Compiler version in `gradle/libs.versions.toml`

### Tests Not Running

**Solution**: Clean and rebuild
```bash
./gradlew clean test --rerun-tasks
```

---

## See Also

- [build-logic/README.md](../build-logic/README.md) - Convention plugin implementation details
- [MODULES.md](MODULES.md) - Which plugin each module uses
- [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md) - Adding new modules
- [TESTING.md](TESTING.md) - Testing configuration