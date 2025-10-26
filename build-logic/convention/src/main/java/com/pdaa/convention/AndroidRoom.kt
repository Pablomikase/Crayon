package com.pdaa.convention

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Configures Room database dependencies and KSP for Android modules
 */
internal fun Project.configureAndroidRoom(
    commonExtension: CommonExtension<*, *, *, *, *, *>
) {
    // Apply KSP plugin
    pluginManager.apply("com.google.devtools.ksp")

    // Configure Room schema location - this needs to be set in the module's build.gradle
    // via ksp { arg("room.schemaLocation", "$projectDir/schemas") }

    dependencies {
        // Room dependencies
        add("implementation", libs.findLibrary("androidx.room.runtime").get())
        add("implementation", libs.findLibrary("androidx.room.ktx").get())
        add("ksp", libs.findLibrary("androidx.room.compiler").get())
    }
}
