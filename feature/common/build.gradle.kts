plugins {
    id("pdaa.android.library.compose")
    alias(libs.plugins.kotlinxSerialization)
}

android {
    namespace = "com.pdaa.crayon.ui.common"

    buildFeatures {
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.activity.compose)

    // Firebase Analytics for AnalyticsManager
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    // Timber for logging
    implementation(libs.timber)

    // Domain dependencies for LocalizationUtils
    implementation(project(":domain:drawing"))
    implementation(project(":domain:sync"))
    implementation(libs.material3)

    // Navigation 3 NavKey type + kotlinx.serialization for @Serializable
    api(libs.androidx.navigation3.runtime)
    api(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)

    // Dependencias para tests instrumentados
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.runner)
}