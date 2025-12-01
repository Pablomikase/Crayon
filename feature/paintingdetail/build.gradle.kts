plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.paintingdetail"
}

dependencies {
    implementation(project(":domain:painting"))
    implementation(libs.coil.compose)
}
