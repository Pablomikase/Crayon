import com.android.build.gradle.LibraryExtension
import com.pdaa.convention.configureAndroidRoom
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin for Room database configuration
 *
 * Configures:
 * - KSP plugin for Room annotation processing
 * - Room runtime, KTX, and compiler dependencies
 * - Schema export location
 *
 * Usage:
 * plugins {
 *     id("pdaa.android.room")
 * }
 */
class AndroidRoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("pdaa.android.library")

            extensions.configure<LibraryExtension> {
                configureAndroidRoom(this)
            }
        }
    }
}
