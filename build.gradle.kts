plugins {
    // Kotlin plugin for Android development
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    // Android plugin for building applications
    id("com.android.application") version "8.7.2" apply false
    // Google Services Plugin for Firebase
    id("com.google.gms.google-services") version "4.4.2" apply false
}


buildscript {
    repositories {
        google()  // Google's repository
        mavenCentral()  // Maven Central repository
    }

    dependencies {
        // Add classpaths for Android Gradle Plugin and Kotlin plugin
        classpath("com.android.tools.build:gradle:8.7.2")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.24")
        classpath ("com.google.gms:google-services:4.3.15") // Latest version
    }
}

// Clean task: This will delete the build directory using the recommended approach
task("clean") {
    delete(project.buildDir) // Updated usage
}
