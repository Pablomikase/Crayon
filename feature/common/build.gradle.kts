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

    // ViewModel + viewModelScope for ForceUpdateViewModel
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Firebase Analytics for AnalyticsManager
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    // Timber for logging
    implementation(libs.timber)

    // Domain dependencies for LocalizationUtils
    implementation(project(":domain:drawing"))
    implementation(project(":domain:sync"))
    implementation(project(":domain:remoteconfig"))
    implementation(libs.material3)

    // Navigation 3 NavKey type + kotlinx.serialization for @Serializable
    api(libs.androidx.navigation3.runtime)
    api(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.arch.core.testing)
    testImplementation(libs.turbine)

    // Dependencias para tests instrumentados
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.runner)
}
