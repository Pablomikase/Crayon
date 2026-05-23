import com.android.build.api.dsl.ApplicationExtension
import com.pdaa.convention.configureApplicationLint
import com.pdaa.convention.configureDetekt
import com.pdaa.convention.configureKotlinAndroid
import com.pdaa.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin for Android Application modules
 *
 * Configures:
 * - Android Application plugin
 * - Kotlin Android plugin
 * - Kotlin and Android base configuration
 * - Application ID, version code, and version name from catalog
 * - Target SDK version
 * - Lint configuration
 *
 * Usage:
 * plugins {
 *     id("pdaa.android.application")
 * }
 */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.jetbrains.kotlin.android")
            }

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)

                defaultConfig {
                    applicationId = libs.findVersion("projectApplicationId").get().toString()
                    versionCode =
                        libs
                            .findVersion("projectVersionCode")
                            .get()
                            .toString()
                            .toInt()
                    versionName = libs.findVersion("projectVersionName").get().toString()
                    targetSdk =
                        libs
                            .findVersion("projectTargetSdk")
                            .get()
                            .toString()
                            .toInt()

                    vectorDrawables {
                        useSupportLibrary = true
                    }
                }

                // Configure lint
                configureApplicationLint(this)
            }

            configureDetekt()
        }
    }
}
