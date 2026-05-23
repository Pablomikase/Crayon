package com.pdaa.convention

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.dsl.Lint
import org.gradle.api.Project

/**
 * Configures Lint for Android modules
 */
private fun Lint.configureLint() {
    // Abort build on errors
    abortOnError = false

    // Check for errors during release builds
    checkReleaseBuilds = true

    // Enable detailed explanation of issues
    explainIssues = true

    // Baseline file for existing issues
    // baseline = file("lint-baseline.xml")

    // HTML report for review
    htmlReport = true
    // htmlOutput = file("build/reports/lint/lint-results.html")

    // XML report for CI/CD
    xmlReport = true
    // xmlOutput = file("build/reports/lint/lint-results.xml")

    // Disable checks that are too noisy or not applicable
    disable +=
        listOf(
            "ObsoleteLintCustomCheck",
            "GradleDependency",
            "NewerVersionAvailable",
            "Typos", // Can be too noisy in Spanish/English mixed code
        )

    // Enable specific checks
    enable +=
        listOf(
            "RtlHardcoded",
            "RtlCompat",
            "RtlEnabled",
        )

    // Treat specific warnings as errors
    error +=
        listOf(
            "StopShip",
            "VisibleForTests",
        )

    // Warning level for specific checks
    warning +=
        listOf(
            "UnusedResources",
            "MissingTranslation",
        )

    // Ignore specific checks
    ignore +=
        listOf(
            "ExtraTranslation", // OK to have translations that don't exist in base
        )

    // Only check source files, not dependencies
    checkDependencies = false

    // Show all issue locations
    showAll = true
}

/**
 * Configure lint for Android Application modules
 */
internal fun Project.configureApplicationLint(extension: ApplicationExtension) {
    extension.lint.configureLint()
}

/**
 * Configure lint for Android Library modules
 */
internal fun Project.configureLibraryLint(extension: LibraryExtension) {
    extension.lint.configureLint()
}
