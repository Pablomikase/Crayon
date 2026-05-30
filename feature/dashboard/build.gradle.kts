plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.ui.dashboard"
}

dependencies {

    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))
    implementation(project(":domain:sync"))
    implementation(project(":feature:paintings"))
    implementation(project(":feature:home"))
    implementation(project(":feature:parents"))

    // Coil for loading remote images
    implementation(libs.coil.compose)

    // Timber for logging
    implementation(libs.timber)

    // Testing dependencies
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
}
