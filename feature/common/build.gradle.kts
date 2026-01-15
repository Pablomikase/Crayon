plugins {
    id("pdaa.android.library.compose")
}

android {
    namespace = "com.pdaa.crayon.ui.common"

    buildFeatures {
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.activity.compose)

    // Firebase Analytics for AnalyticsManager
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    // Timber for logging
    implementation(libs.timber)

    // Domain dependencies for LocalizationUtils
    implementation(project(":domain:drawing"))
    implementation(project(":domain:sync"))
    implementation(libs.material3)

    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.13.9")

    // Dependencias para tests instrumentados
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.test:runner:1.5.2")
}