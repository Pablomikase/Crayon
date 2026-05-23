import com.pdaa.convention.configureDetekt
import com.pdaa.convention.libs
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

/**
 * Convention plugin for pure Kotlin/JVM library modules (domain layer)
 *
 * Usage: Apply to domain modules that don't require Android dependencies
 *
 * Example:
 * plugins {
 *     id("pdaa.jvm.library")
 * }
 */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlin.jvm")
            }

            // Configure Java compatibility
            extensions.configure<JavaPluginExtension> {
                sourceCompatibility = JavaVersion.VERSION_21
                targetCompatibility = JavaVersion.VERSION_21
            }

            // Configure Kotlin compiler options
            configureKotlinJvm()

            // Add common dependencies
            dependencies {
                add("implementation", libs.findLibrary("kotlinx.coroutines.core").get())
            }

            configureDetekt()
        }
    }

    private fun Project.configureKotlinJvm() {
        tasks.withType<KotlinCompile>().configureEach {
            compilerOptions {
                jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
            }
        }
    }
}
