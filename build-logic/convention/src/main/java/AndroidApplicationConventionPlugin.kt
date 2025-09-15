import com.android.build.api.dsl.ApplicationExtension
import com.pdaa.convention.configureKotlinAndroid
import com.pdaa.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin: Plugin<Project> {
    /*override fun apply(target: Project) {
        target.run {
            pluginManager.run {
                apply("com.android.application")
                apply("org.jetbrains.kotlin.android")
            }
            extensions.configure<ApplicationExtension>{
                defaultConfig{
                    applicationId = libs.findVersion("projectApplicationId").get().toString()
                    versionCode = libs.findVersion("projectVersionCode").get().toString().toInt()
                    versionName = libs.findVersion("projectVersionName").get().toString()
                    targetSdk = libs.findVersion("projectTargetSdkVersion").get().toString().toInt()
                    *//*minSdk = libs.findVersion("projectMinSdkVersion").get().toString().toInt()
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"*//*
                }
                configureKotlinAndroid(this)
            }
        }
    }*/
    override fun apply(target: Project) {
         with(target){
                with(pluginManager){
                    apply("com.android.application")
                    apply("org.jetbrains.kotlin.android")
                }
                extensions.configure<ApplicationExtension> {
                    configureKotlinAndroid(this)
                    defaultConfig.targetSdk = 36
                }
         }

    }


}