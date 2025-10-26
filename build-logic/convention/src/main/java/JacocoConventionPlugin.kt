import com.android.build.api.dsl.CommonExtension
import com.pdaa.convention.configureJacoco
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin for Jacoco code coverage configuration
 *
 * Configures:
 * - Jacoco plugin and version
 * - Coverage for debug builds
 * - Test task configuration
 * - Unified coverage report generation
 * - File filters for generated code
 *
 * Usage:
 * plugins {
 *     id("pdaa.android.jacoco")
 * }
 */
class JacocoConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            when {
                pluginManager.hasPlugin("com.android.application") -> {
                    extensions.configure<com.android.build.api.dsl.ApplicationExtension> {
                        configureJacoco(this)
                    }
                }
                pluginManager.hasPlugin("com.android.library") -> {
                    extensions.configure<com.android.build.gradle.LibraryExtension> {
                        configureJacoco(this)
                    }
                }
            }
        }
    }
}
