import com.pdaa.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * Convention plugin for Koin Dependency Injection configuration
 *
 * Configures:
 * - Koin for Compose dependencies
 * - ViewModel integration
 *
 * Usage:
 * plugins {
 *     id("pdaa.android.koin")
 * }
 */
class AndroidKoinConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            dependencies {
                add("implementation", libs.findLibrary("koin.androidx.compose").get())
            }
        }
    }
}
