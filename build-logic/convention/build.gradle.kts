plugins {
    `kotlin-dsl`
}

group = "com.pdaa.crayon.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.android.tools.common)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.room.gradlePlugin)
    compileOnly(libs.google.services.gradlePlugin)
    compileOnly(libs.firebase.crashlytics.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "pdaa.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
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

        register("androidFeature") {
            id = "pdaa.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }

        register("androidTest") {
            id = "pdaa.android.test"
            implementationClass = "AndroidTestConventionPlugin"
        }

        register("androidRoom") {
            id = "pdaa.android.room"
            implementationClass = "AndroidRoomConventionPlugin"
        }

        register("androidLint") {
            id = "pdaa.android.lint"
            implementationClass = "AndroidLintConventionPlugin"
        }

        register("androidJacoco") {
            id = "pdaa.android.jacoco"
            implementationClass = "JacocoConventionPlugin"
        }

        register("androidKoin") {
            id = "pdaa.android.koin"
            implementationClass = "AndroidKoinConventionPlugin"
        }

        register("androidFirebase") {
            id = "pdaa.android.firebase"
            implementationClass = "AndroidFirebaseConventionPlugin"
        }

        register("jvmLibrary") {
            id = "pdaa.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }

        register("jvmRetrofit") {
            id = "pdaa.jvm.retrofit"
            implementationClass = "JvmRetrofitConventionPlugin"
        }
    }
}
