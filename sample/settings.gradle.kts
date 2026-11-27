// The sample is its own Gradle build and consumes the library the way an app does. By default it includeBuild()s the
// library (an app with this repo at libs/raven-pill writes includeBuild("libs/raven-pill")); with -Ppill.include=true
// it include()s the module directory instead, under this build's plugins. CI builds both ways.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        id("com.android.application") version "8.11.1"
        id("org.jetbrains.kotlin.android") version "2.2.0"
        id("org.jetbrains.kotlin.plugin.compose") version "2.2.0"
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "raven-pill-sample"

include(":app")
if (providers.gradleProperty("pill.include").orNull == "true") {
    include(":pill")
    project(":pill").projectDir = file("../pill")
} else {
    includeBuild("..")
}
