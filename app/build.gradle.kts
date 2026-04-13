

plugins {
    id("pdaa.android.application")
    id("pdaa.android.application.compose")
    id("pdaa.android.koin")
    id("pdaa.android.firebase")
    id("pdaa.android.jacoco")
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlinxSerialization)
}

android {
    namespace = "com.pdaa.crayon"

    buildFeatures {
        buildConfig = true
    }

    // Most configuration is handled by convention plugins:
    // - pdaa.android.application: compileSdk, minSdk, targetSdk, applicationId, versionCode, versionName
    // - pdaa.android.application.compose: Compose setup
    // - pdaa.android.jacoco: Test coverage, test options

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

// Jacoco configuration is now handled by pdaa.android.jacoco convention plugin
// The base configuration provides coverage for this module only
// If you need multi-module coverage, you can extend the jacocoTestReport task here
dependencies {
    // Feature modules
    implementation(project(":feature:dashboard"))
    implementation(project(":feature:paintingcanvas"))
    implementation(project(":feature:paintings"))
    implementation(project(":feature:paintingdetail"))
    implementation(project(":feature:home"))
    implementation(project(":feature:common"))
    implementation(project(":feature:notifications"))

    // Domain modules
    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))
    implementation(project(":domain:sync"))

    // Data modules
    implementation(project(":data:network"))

    // App-specific dependencies (not provided by convention plugins)

    // Activity Compose
    implementation(libs.androidx.activity.compose)

    // Navigation - provided by features, but app needs it for NavHost
    implementation(libs.androidx.navigation.compose)

    // Room - Database implementation
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // DataStore
    implementation(libs.androidx.datastore.preferences)

    // Lottie animations
    implementation(libs.lottie.compose)

    // Glide for image loading
    implementation(libs.glide)

    // Networking - Required for NetworkModule
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)

    // Logging
    implementation(libs.timber)

    // WorkManager - Background sync
    implementation(libs.androidx.work.runtime.ktx)

    // Note: The following are now provided by convention plugins:
    // - Core KTX, Lifecycle: pdaa.android.application
    // - Compose dependencies: pdaa.android.application.compose
    // - Koin: pdaa.android.koin
    // - Firebase: pdaa.android.firebase
    // - Testing dependencies: pdaa.android.jacoco
}