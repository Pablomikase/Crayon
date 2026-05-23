package com.pdaa.convention

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.gradle.testing.jacoco.plugins.JacocoPluginExtension
import org.gradle.testing.jacoco.tasks.JacocoReport

/**
 * Configures Jacoco code coverage for Android modules
 */
internal fun Project.configureJacoco(commonExtension: CommonExtension<*, *, *, *, *, *>) {
    // Apply Jacoco plugin
    pluginManager.apply("jacoco")

    // Configure Jacoco version
    extensions.configure<JacocoPluginExtension> {
        toolVersion = libs.findVersion("jacoco").get().toString()
    }

    // Configure testing first (includes test dependencies)
    configureAndroidTesting(commonExtension)

    // Enable coverage for debug builds
    commonExtension.buildTypes {
        getByName("debug") {
            enableAndroidTestCoverage = true
            enableUnitTestCoverage = true
        }
    }

    // Configure test tasks to generate execution data
    tasks.withType<Test>().configureEach {
        extensions.configure(org.gradle.testing.jacoco.plugins.JacocoTaskExtension::class.java) {
            isIncludeNoLocationClasses = true
            excludes = listOf("jdk.internal.*")
        }
    }

    // Create unified coverage report task
    tasks.register<JacocoReport>("jacocoTestReport") {
        dependsOn("testDebugUnitTest")

        reports {
            xml.required.set(true)
            html.required.set(true)
        }

        // Standard file filters
        val fileFilter =
            listOf(
                "**/R.class",
                "**/R\$*.class",
                "**/BuildConfig.*",
                "**/Manifest*.*",
                "**/*Test*.*",
                "**/*ComposableSingletons*.*",
                "**/*\$\$serializer.*",
                "**/*_Factory.*",
                "**/*_MembersInjector.*",
                "**/Dagger*.*",
                "**/*Module.*",
                "**/*Component.*",
                "**/*\$Lambda$*.*",
            )

        classDirectories.setFrom(
            files(
                fileTree("$buildDir/intermediates/javac/debug/classes") {
                    exclude(fileFilter)
                },
                fileTree("$buildDir/tmp/kotlin-classes/debug") {
                    exclude(fileFilter)
                },
            ),
        )

        sourceDirectories.setFrom(
            files(
                "src/main/java",
                "src/main/kotlin",
            ),
        )

        executionData.setFrom(
            fileTree(buildDir).include(
                "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
                "outputs/code_coverage/debugAndroidTest/connected/coverage.ec",
                "jacoco/testDebugUnitTest.exec",
            ),
        )
    }
}
