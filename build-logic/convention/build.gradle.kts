plugins {
    `kotlin-dsl`
}

group="com.pdaa.crayon.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    /*compileOnly(libs.android.tools.common)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.room.gradlePlugin)*/
}

gradlePlugin{
    plugins {
        register("androidApplication"){
            id="pdaa.android.application"
            implementationClass="AndroidApplicationConventionPlugin"
        }

        register("androidApplicationCompose") {
            id = "pdaa.android.application.compose"
            implementationClass = "AndroidApplicationComposeConventionPlugin"
        }

        register("androidLibrary") {
            id = "pdaa.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "pdaa.android.library.compose"
            implementationClass = "AndroidLibraryComposeConventionPlugin"
        }

        register("androidFeature"){
            id="pdaa.android.feature"
            implementationClass="AndroidFeatureConventionPlugin"
        }

        register("jvmRetrofit") {
            id = "pdaa.jvm.retrofit"
            implementationClass = "JvmRetrofitConventionPlugin"
        }

    }
}