plugins {
    id("pdaa.android.feature")
}

android {
    namespace = "com.pdaa.crayon.paintingcanvas"
}

dependencies {
    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))

    // Testing dependencies
    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
}
