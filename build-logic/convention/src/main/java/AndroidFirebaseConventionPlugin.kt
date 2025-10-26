import com.pdaa.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Convention plugin for Firebase configuration
 *
 * Configures:
 * - Google Services plugin
 * - Firebase Crashlytics plugin
 * - Firebase BOM (Bill of Materials)
 * - Firebase Analytics
 * - Firebase Crashlytics
 *
 * Usage:
 * plugins {
 *     id("pdaa.android.firebase")
 * }
 */
class AndroidFirebaseConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            // Apply Firebase plugins
            pluginManager.apply("com.google.gms.google-services")
            pluginManager.apply("com.google.firebase.crashlytics")

            dependencies {
                // Firebase BOM - ensures compatible versions
                add("implementation", platform(libs.findLibrary("firebase.bom").get()))

                // Firebase services
                add("implementation", libs.findLibrary("firebase.analytics").get())
                add("implementation", libs.findLibrary("firebase.crashlytics").get())
            }
        }
    }
}
