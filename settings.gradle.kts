pluginManagement {
    repositories {
        google()   // Add Google's repository for Android tools
        mavenCentral()  // Add Maven Central repository for dependencies
        gradlePluginPortal()  // Add Gradle Plugin Portal for plugins
    }
}

dependencyResolutionManagement {
    repositories {
        google()  // Add Google's repository
        mavenCentral()  // Add Maven Central repository
    }
}

rootProject.name = "AgriMarketplace"
include(":app")
  // Make sure this matches your project name
