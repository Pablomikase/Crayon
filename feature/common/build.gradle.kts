plugins {
    id("pdaa.android.library.compose")
}

android {
    namespace = "com.pdaa.crayon.ui.common"
}

dependencies {

    implementation(libs.androidx.activity.compose)
}