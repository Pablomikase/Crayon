plugins {
    id("pdaa.android.library.compose")
}

android {
    namespace = "com.pdaa.crayon.notifications"
}

dependencies {
    // Feature common (theme, design tokens)
    implementation(project(":feature:common"))

    // Domain layer (for UserPreferencesDataSource)
    implementation(project(":domain:painting"))

    // Firebase (BOM + messaging)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    // Activity Compose (for permission launcher)
    implementation(libs.androidx.activity.compose)

    // Timber for logging
    implementation(libs.timber)
}
