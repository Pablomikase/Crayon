import com.github.triplet.gradle.androidpublisher.ReleaseStatus
import java.util.Properties

plugins {
    id("pdaa.android.application")
    id("pdaa.android.application.compose")
    id("pdaa.android.koin")
    id("pdaa.android.firebase")
    id("pdaa.android.jacoco")
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlinxSerialization)
    alias(libs.plugins.gradle.play.publisher)
}

val localProps =
    Properties().apply {
        val f = rootProject.file("local.properties")
        if (f.exists()) f.inputStream().use { load(it) }
    }

fun secret(key: String): String? = System.getenv(key) ?: localProps.getProperty(key)

android {
    namespace = "com.pdaa.crayon"

    buildFeatures {
        buildConfig = true
    }

    // Most configuration is handled by convention plugins:
    // - pdaa.android.application: compileSdk, minSdk, targetSdk, applicationId, versionCode, versionName
    // - pdaa.android.application.compose: Compose setup
    // - pdaa.android.jacoco: Test coverage, test options

    signingConfigs {
        create("release") {
            secret("KEYSTORE_FILE")?.let { storeFile = file(it) }
            storePassword = secret("KEYSTORE_PASSWORD")
            keyAlias = secret("KEY_ALIAS")
            keyPassword = secret("KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

play {
    serviceAccountCredentials.set(
        file(secret("PLAY_CREDENTIALS_PATH") ?: "play-key.json"),
    )
    track.set("internal")
    defaultToAppBundles.set(true)
    releaseStatus.set(ReleaseStatus.DRAFT)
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
    implementation(project(":feature:parents"))

    // Domain modules
    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))
    implementation(project(":domain:sync"))
    implementation(project(":domain:remoteconfig"))

    // Data modules
    implementation(project(":data:network"))

    // App-specific dependencies (not provided by convention plugins)

    // Activity Compose
    implementation(libs.androidx.activity.compose)

    // Navigation 3 — root NavDisplay lives here in MainActivity
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)

    // Material 3 Adaptive — list-detail scaffold + navigation suite
    implementation(libs.androidx.material3.adaptive)
    implementation(libs.androidx.material3.adaptive.layout)
    implementation(libs.androidx.material3.adaptive.navigation)
    implementation(libs.androidx.material3.adaptive.navigation.suite)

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

    // Firebase Remote Config (BoM provided by pdaa.android.firebase)
    implementation(libs.firebase.config)

    // Coroutines bridge for Play Services Tasks (Task.await())
    implementation(libs.kotlinx.coroutines.play.services)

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
