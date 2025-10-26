import com.android.build.gradle.LibraryExtension
import com.pdaa.convention.configureAndroidTesting
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin for Android testing configuration
 *
 * Configures:
 * - Unit testing dependencies (JUnit, Mockito, Mockk, Coroutines Test)
 * - Instrumented testing dependencies (AndroidX Test, Espresso)
 * - Test options (animations, orchestrator)
 * - Packaging options for test resources
 *
 * Usage:
 * plugins {
 *     id("pdaa.android.test")
 * }
 */
class AndroidTestConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            extensions.configure<LibraryExtension> {
                configureAndroidTesting(this)
            }
        }
    }
}
