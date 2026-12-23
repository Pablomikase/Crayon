plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.paintingcanvas"

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

dependencies {
    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))
    implementation(project(":feature:notifications"))

    // Lottie for animations
    implementation(libs.lottie.compose)

    // Coil for image loading (including SVG support)
    implementation(libs.coil.compose)
    implementation(libs.coil.svg)

    // Timber for logging
    implementation(libs.timber)

    // Activity Compose (for permission launcher)
    implementation(libs.androidx.activity.compose)

    // Testing dependencies
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.arch.core.testing)

    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.ui.test.manifest)
}
