pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Crayon"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
include(":app")
include(":dashboard:data")
include(":dashboard:domain")
include(":dashboard:presentation")
include(":canvas:data")
include(":canvas:presentation")
include(":canvas:domain")
include(":catalog:data")
include(":catalog:presentation")
include(":catalog:domain")
