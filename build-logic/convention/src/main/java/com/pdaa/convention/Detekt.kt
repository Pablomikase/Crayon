package com.pdaa.convention

import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

internal fun Project.configureDetekt() {
    pluginManager.apply("io.gitlab.arturbosch.detekt")

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        allRules = false
        config.setFrom(files("${rootProject.projectDir}/config/detekt/detekt.yml"))
        baseline = file("$projectDir/detekt-baseline.xml")
        parallel = true
    }

    dependencies {
        add("detektPlugins", libs.findLibrary("detekt.formatting").get())
        add("detektPlugins", libs.findLibrary("detekt.compose.rules").get())
    }
}
