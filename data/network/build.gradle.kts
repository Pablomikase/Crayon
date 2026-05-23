plugins {
    id("pdaa.jvm.library")
    alias(libs.plugins.kotlinxSerialization)
}

dependencies {
    implementation(project(":domain:sync"))

    implementation(libs.okhttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
}
