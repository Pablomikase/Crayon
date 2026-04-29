plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.home"
}

dependencies {
    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))
    implementation(project(":domain:sync"))
    implementation(libs.androidx.compose.foundation)

    // Lottie for hero mode picker animations
    implementation(libs.lottie.compose)
}
