package com.pdaa.convention

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Configures testing dependencies and options for Android modules
 */
internal fun Project.configureAndroidTesting(
    commonExtension: CommonExtension<*, *, *, *, *, *>
) {
    commonExtension.apply {
        defaultConfig {
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }

        testOptions {
            unitTests {
                isReturnDefaultValues = true
                isIncludeAndroidResources = true
            }
            animationsDisabled = true
            execution = "ANDROIDX_TEST_ORCHESTRATOR"
        }

        packaging {
            resources {
                excludes += "/META-INF/{AL2.0,LGPL2.1}"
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

    dependencies {
        // Unit Testing
        add("testImplementation", libs.findLibrary("junit").get())
        add("testImplementation", libs.findLibrary("mockito.core").get())
        add("testImplementation", libs.findLibrary("mockito.kotlin").get())
        add("testImplementation", libs.findLibrary("kotlinx.coroutines.test").get())
        add("testImplementation", libs.findLibrary("androidx.arch.core.testing").get())
        add("testImplementation", libs.findLibrary("mockk").get())
        add("testImplementation", libs.findLibrary("turbine").get())

        // Instrumented Testing
        add("androidTestImplementation", libs.findLibrary("androidx.junit").get())
        add("androidTestImplementation", libs.findLibrary("androidx.espresso.core").get())
        add("androidTestImplementation", libs.findLibrary("androidx.test.junit").get())
        add("androidTestImplementation", libs.findLibrary("androidx.test.runner").get())
        add("androidTestImplementation", libs.findLibrary("androidx.test.rules").get())
        add("androidTestImplementation", libs.findLibrary("mockk.android").get())
        add("androidTestImplementation", libs.findLibrary("kotlinx.coroutines.test").get())

        // Android Test Orchestrator
        add("androidTestUtil", libs.findLibrary("androidx.test.orchestrator").get())
    }
}

/**
 * Configures testing for Compose modules
 */
internal fun Project.configureComposeTesting() {
    dependencies {
        add("androidTestImplementation", libs.findLibrary("androidx.ui.test.junit4").get())
        add("androidTestImplementation", libs.findLibrary("androidx.navigation.testing").get())
        add("androidTestImplementation", libs.findLibrary("androidx.espresso.intents").get())
        add("debugImplementation", libs.findLibrary("androidx.ui.test.manifest").get())
    }
}
