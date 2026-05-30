plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.parents"
}

dependencies {
    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))

    implementation(libs.coil.compose)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
