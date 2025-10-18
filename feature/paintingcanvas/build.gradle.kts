plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.paintingcanvas"
}

dependencies {
    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))
}
