import com.pdaa.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply {
                apply("pdaa.android.library.compose")
            }

            dependencies {
                add("implementation", project(":feature:common"))
                add(
                    "implementation",
                    libs.findLibrary("androidx.lifecycle.viewmodel.compose").get(),
                )
                add(
                    "implementation",
                    libs.findLibrary("koin.androidx.compose").get(),
                )
                add(
                    "implementation",
                    libs.findLibrary("androidx.navigation3.runtime").get(),
                )
                add(
                    "implementation",
                    libs.findLibrary("androidx.navigation3.ui").get(),
                )
                add(
                    "implementation",
                    libs.findLibrary("androidx.lifecycle.viewmodel.navigation3").get(),
                )
                add(
                    "implementation",
                    libs.findLibrary("androidx.material3.adaptive").get(),
                )
                add(
                    "implementation",
                    libs.findLibrary("androidx.material3.adaptive.layout").get(),
                )
                add(
                    "implementation",
                    libs.findLibrary("androidx.material3.adaptive.navigation").get(),
                )
                add(
                    "implementation",
                    libs.findLibrary("androidx.material3.adaptive.navigation.suite").get(),
                )
            }
        }
    }
}
