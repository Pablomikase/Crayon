plugins {
    id("pdaa.android.feature")

}

android {
    namespace = "com.pdaa.crayon.ui.dashboard"
}

dependencies {

    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))
    implementation(project(":feature:paintings"))

}