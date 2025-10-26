import com.android.build.gradle.LibraryExtension
import com.pdaa.convention.configureLibraryLint
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin for Android Lint configuration
 *
 * Configures:
 * - Lint checks and rules
 * - Report generation (HTML, XML)
 * - Baseline for existing issues
 * - Disabled/enabled checks
 * - Error and warning levels
 *
 * Usage:
 * plugins {
 *     id("pdaa.android.lint")
 * }
 */
class AndroidLintConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            when {
                pluginManager.hasPlugin("com.android.application") -> {
                    extensions.configure<com.android.build.gradle.AppExtension> {
                        // For application modules, lint is configured differently
                        // This would require importing AppExtension
                    }
                }
                pluginManager.hasPlugin("com.android.library") -> {
                    extensions.configure<LibraryExtension> {
                        configureLibraryLint(this)
                    }
                }
            }
        }
    }
}
