plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.paintingcanvas"
}

dependencies {
    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))

    // Lottie for animations
    implementation(libs.lottie.compose)

    // Testing dependencies
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.arch.core.testing)
}
