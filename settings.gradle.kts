pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // AndroidX Snapshots repository for latest Material 3 Expressive components
        maven {
            url = uri("https://androidx.dev/snapshots/latest/artifacts/repository")
        }
    }
}

rootProject.name = "Crayon"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
include(":app")
include(":feature:dashboard")
include(":feature:paintingcanvas")
include(":feature:paintings")
include(":feature:paintingdetail")
include(":feature:home")
include(":domain:painting")
include(":domain:drawing")
include(":domain:sync")
include(":domain:remoteconfig")
include(":data:network")
include(":feature:common")
include(":feature:notifications")
include(":feature:parents")
