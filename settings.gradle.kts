pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        // AGP 8.7.1 para Ladybug 2024.2.1
        id("com.android.application")    version "8.7.1"
        // Kotlin 2.0.0 (ya lo tenías)
        id("org.jetbrains.kotlin.android")        version "2.0.0"
        // Compose compiler plugin 2.0.0
        id("org.jetbrains.kotlin.plugin.compose") version "2.0.0"
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "1erParcialArqui"
include(":app")
