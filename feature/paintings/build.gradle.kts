plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.paintings"
}

dependencies {
    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))
    implementation(libs.coil.compose)
}
