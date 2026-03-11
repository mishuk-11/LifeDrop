// LifeDrop/build.gradle.kts

// Retaining this block to define repositories for plugin loading
buildscript {
    repositories {
        google()
        mavenCentral()
    }
}

plugins {
    // FIX: All plugin versions are now sourced from libs.versions.toml
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.ksp) apply false
}

allprojects {
}