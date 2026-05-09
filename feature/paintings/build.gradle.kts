plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.paintings"
}

dependencies {
    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))
    implementation(project(":feature:paintingdetail"))
    implementation(libs.coil.compose)
}
