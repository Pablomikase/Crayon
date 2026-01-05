# Build Logic: Convention Plugins

This module contains Gradle convention plugins for standardized module configuration.

## Purpose

Convention plugins provide:
- Reusable build configuration across modules
- Centralized dependency management
- Consistent plugin application
- Reduced build.gradle.kts boilerplate

## Convention Plugins

| Plugin | ID | Purpose |
|--------|-----|---------|
| `AndroidApplicationConventionPlugin` | `pdaa.android.application` | Base Android application configuration |
| `AndroidApplicationComposeConventionPlugin` | `pdaa.android.application.compose` | Android app + Jetpack Compose |
| `AndroidLibraryConventionPlugin` | `pdaa.android.library` | Base Android library |
| `AndroidLibraryComposeConventionPlugin` | `pdaa.android.library.compose` | Android library + Compose |
| `AndroidFeatureConventionPlugin` | `pdaa.android.feature` | Feature module (Compose + Navigation + Koin) |
| `AndroidFirebaseConventionPlugin` | `pdaa.android.firebase` | Firebase setup |
| `AndroidKoinConventionPlugin` | `pdaa.android.koin` | Koin dependency injection |
| `AndroidRoomConventionPlugin` | `pdaa.android.room` | Room database |
| `AndroidTestConventionPlugin` | `pdaa.android.test` | Testing setup |
| `AndroidLintConventionPlugin` | `pdaa.android.lint` | Lint configuration |
| `JvmLibraryConventionPlugin` | `pdaa.jvm.library` | Pure Kotlin library |
| `JvmRetrofitConventionPlugin` | `pdaa.jvm.retrofit` | Retrofit + Moshi |
| `JacocoConventionPlugin` | `pdaa.jacoco` | Code coverage |

## Plugin Structure Example

### AndroidFeatureConventionPlugin

```kotlin
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            // Apply base plugins
            pluginManager.apply("pdaa.android.library.compose")

            // Configure Android extension
            extensions.configure<LibraryExtension>("android") {
                // Android configuration
            }

            // Add feature-specific dependencies
            dependencies {
                add("implementation", project(":feature:common"))
                add("implementation", libs.findLibrary("androidx.navigation.compose").get())
                add("implementation", libs.findLibrary("koin.android").get())
                add("implementation", libs.findLibrary("koin.androidx.compose").get())
            }
        }
    }
}
```

**What this provides**:
- Android library setup with Compose
- Dependency on `:feature:common`
- Compose Navigation
- Koin DI

## Usage in Modules

### Feature Module Example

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

### Domain Module Example

```kotlin
// domain/mydomain/build.gradle.kts
plugins {
    id("pdaa.jvm.library")
}

dependencies {
    // Pure Kotlin dependencies only
}
```

### Network Module Example

```kotlin
// data/network/build.gradle.kts
plugins {
    id("pdaa.jvm.retrofit")
}

dependencies {
    implementation(project(":domain:drawing"))
}
```

## Creating a New Convention Plugin

### Step 1: Create Plugin File

In `build-logic/convention/src/main/java/`:

```kotlin
import org.gradle.api.Plugin
import org.gradle.api.Project

class MyCustomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            // Apply base plugins
            pluginManager.apply("pdaa.android.library")

            // Add dependencies
            dependencies {
                add("implementation", libs.findLibrary("my-library").get())
            }
        }
    }
}
```

### Step 2: Register Plugin

In `build-logic/convention/build.gradle.kts`:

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

### Step 3: Use in Module

```kotlin
plugins {
    id("pdaa.android.mycustom")
}
```

## Benefits

### Without Convention Plugins

```kotlin
// Repeated in every feature module
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    compileSdk = 35
    defaultConfig {
        minSdk = 24
        targetSdk = 35
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.8.0"
    }
}

dependencies {
    implementation(project(":feature:common"))
    implementation(libs.androidx.navigation.compose)
    implementation(libs.koin.android)
    // ... 10+ more lines
}
```

### With Convention Plugin

```kotlin
// One line!
plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.myfeature"
}
```

## Common Patterns

### Compose Setup

All Compose modules apply:
- Kotlin Compose plugin
- Compose BOM for version management
- Material3 dependency
- Compose UI dependencies

### Android Configuration

All Android modules configure:
- compileSdk = 35
- minSdk = 24
- targetSdk = 35
- JVM target = 17
- Kotlin compiler options

### Testing Setup

Test plugins configure:
- JUnit
- MockK
- Turbine (for Flow testing)
- Coroutines Test

## Troubleshooting

### Plugin Not Found

```bash
# Rebuild build-logic
./gradlew :build-logic:convention:build
```

### Changes Not Reflected

```bash
# Stop Gradle daemon
./gradlew --stop

# Rebuild
./gradlew build
```

## See Also

- [/docs/BUILD_SYSTEM.md](../docs/BUILD_SYSTEM.md) - Build system overview
- [/docs/MODULES.md](../docs/MODULES.md) - Which plugin each module uses
- [/docs/DEVELOPMENT_GUIDE.md](../docs/DEVELOPMENT_GUIDE.md) - Adding new modules