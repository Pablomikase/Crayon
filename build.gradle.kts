// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.12.0" apply false
    alias(libs.plugins.compose.compiler) apply false
    id("com.google.gms.google-services") version "4.4.3" apply false
    id("com.android.library") version "8.12.0" apply false
    id("org.jetbrains.kotlin.jvm") version "2.0.0" apply false
    /*alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false*/
}
buildscript {
    repositories {
        // Make sure that you have the following two repositories
        google()  // Google's Maven repository
        mavenCentral()  // Maven Central repository
    }

    dependencies {
        classpath(libs.android.gradlePlugin)
        // Make sure that you have the Google services Gradle plugin dependency
        classpath (libs.google.services)
        // Add the dependency for the Crashlytics Gradle plugin
        classpath (libs.firebase.crashlytics.gradle)
    }
}

