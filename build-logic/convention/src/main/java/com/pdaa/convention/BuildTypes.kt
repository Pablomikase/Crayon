package com.pdaa.convention

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.ApplicationBuildType
import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project

/**
 * Configures standard build types for Android application modules
 */
internal fun Project.configureApplicationBuildTypes(
    extension: ApplicationExtension
) {
    extension.apply {
        buildTypes {
            getByName("debug") {
                configureDebugBuildType()
            }

            getByName("release") {
                configureReleaseBuildType(this@configureApplicationBuildTypes)
            }
        }
    }
}

/**
 * Configures debug build type
 */
private fun ApplicationBuildType.configureDebugBuildType() {
    isMinifyEnabled = false
    isShrinkResources = false
    isDebuggable = true
    applicationIdSuffix = ".debug"
    versionNameSuffix = "-debug"
}

/**
 * Configures release build type with ProGuard optimization
 */
private fun ApplicationBuildType.configureReleaseBuildType(project: Project) {
    isMinifyEnabled = true
    isShrinkResources = true
    isDebuggable = false

    proguardFiles(
        project.file("proguard-android-optimize.txt"),
        project.file("proguard-rules.pro")
    )

    // Use default ProGuard file from Android SDK
    // This is automatically added by AGP but making it explicit
}

/**
 * Configures library build types (simplified version)
 */
internal fun Project.configureLibraryBuildTypes(
    extension: com.android.build.gradle.LibraryExtension
) {
    extension.apply {
        buildTypes {
            getByName("debug") {
                // Libraries don't need special debug configuration
            }

            getByName("release") {
                isMinifyEnabled = false
                proguardFiles(
                    getDefaultProguardFile("proguard-android-optimize.txt"),
                    "proguard-rules.pro"
                )
            }
        }
    }
}
