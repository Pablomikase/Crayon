import java.util.Locale

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    alias(libs.plugins.ksp)
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    alias(libs.plugins.kotlin.compose)
    jacoco
}

android {
    namespace = "com.pdaa.crayon"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.pdaa.crayon"
        minSdk = 24
        targetSdk = 36
        versionCode = 8
        versionName = "1.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }

        debug {
            enableAndroidTestCoverage = true
            enableUnitTestCoverage = true
        }
    }
    testOptions {
        unitTests {
            isReturnDefaultValues = true
            isIncludeAndroidResources = true
        }
        // Configuración para tests instrumentados
        animationsDisabled = true
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.6.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            // Exclusiones para resolver conflictos de JUnit Jupiter
            excludes += "META-INF/LICENSE.md"
            excludes += "META-INF/LICENSE.txt"
            excludes += "META-INF/LICENSE"
            excludes += "META-INF/NOTICE.md"
            excludes += "META-INF/NOTICE.txt"
            excludes += "META-INF/NOTICE"
            excludes += "META-INF/ASL2.0"
            excludes += "META-INF/*.kotlin_module"
        }
    }
}

jacoco {
    toolVersion = "0.8.13"
}

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest", "createDebugCoverageReport") // Agregar tests instrumentados

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    val fileFilter = listOf(
        "**/R.class",
        "**/R\$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Test*.*",
        // Agregar exclusiones para Compose
        "**/*ComposableSingletons*.*",
        "**/*\$\$serializer.*"
    )

    classDirectories.setFrom(
        files(
            // Clases del módulo app
            fileTree("${buildDir}/intermediates/javac/debug/classes") {
                exclude(fileFilter)
            },
            fileTree("${buildDir}/tmp/kotlin-classes/debug") {
                exclude(fileFilter)
            },
            // Clases de otros módulos que usa app
            fileTree("${project(":feature:dashboard").buildDir}/tmp/kotlin-classes/debug") {
                exclude(fileFilter)
            },
            fileTree("${project(":feature:common").buildDir}/tmp/kotlin-classes/debug") {
                exclude(fileFilter)
            },
            fileTree("${project(":domain:painting").buildDir}/tmp/kotlin-classes/debug") {
                exclude(fileFilter)
            },
            fileTree("${project(":domain:drawing").buildDir}/tmp/kotlin-classes/debug") {
                exclude(fileFilter)
            }
        )
    )

    sourceDirectories.setFrom(
        files(
            "src/main/java",
            "src/main/kotlin",
            // Fuentes de otros módulos
            "${project(":feature:dashboard").projectDir}/src/main/java",
            "${project(":feature:dashboard").projectDir}/src/main/kotlin",
            "${project(":feature:common").projectDir}/src/main/java",
            "${project(":feature:common").projectDir}/src/main/kotlin",
            "${project(":domain:painting").projectDir}/src/main/java",
            "${project(":domain:painting").projectDir}/src/main/kotlin",
            "${project(":domain:drawing").projectDir}/src/main/java",
            "${project(":domain:drawing").projectDir}/src/main/kotlin"
        )
    )

    executionData.setFrom(
        fileTree(buildDir).include(
            "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
            "outputs/code_coverage/debugAndroidTest/connected/coverage.ec", // Tests instrumentados
            "jacoco/testDebugUnitTest.exec"
        )
    )
}
dependencies {

    implementation(project(":feature:dashboard"))
    implementation(project(":feature:paintingcanvas"))
    implementation(project(":feature:common"))
    implementation(project(":domain:painting"))
    implementation(project(":domain:drawing"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose BOM - debe ir antes que otras dependencias de Compose
    implementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    //lottie
    implementation(libs.lottie.compose)

    //navigation
    implementation(libs.androidx.navigation.compose)

    //material design extended
    implementation(libs.androidx.material.icons.extended)

    //viewModel
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    //koin
    implementation(libs.koin.androidx.compose)

    //Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    //DataStore
    implementation(libs.androidx.datastore.preferences)

    //Glide
    implementation(libs.glide)

    //Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)

    // Testing - Unit Tests
    testImplementation(libs.junit)
    testImplementation("org.mockito:mockito-core:5.7.0")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.2.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation("app.cash.turbine:turbine:1.0.0")

    // Testing - Instrumented Tests
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test:runner:1.5.2")
    androidTestImplementation("androidx.test:rules:1.5.0")
    androidTestImplementation("androidx.navigation:navigation-testing:2.7.5")
    androidTestImplementation("androidx.test.espresso:espresso-intents:3.5.1")
    androidTestImplementation("io.mockk:mockk-android:1.13.8")
    androidTestImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.compose.ui:ui-test-manifest")

    // Android Test Orchestrator
    androidTestUtil("androidx.test:orchestrator:1.4.2")

    // Debug dependencies
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}