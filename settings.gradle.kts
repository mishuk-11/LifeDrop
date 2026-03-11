// LifeDrop/settings.gradle.kts

pluginManagement {
    repositories {
        // Crucial: Must include google() to find KSP, Hilt, and AGP
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "LifeDrop"
include(":app")