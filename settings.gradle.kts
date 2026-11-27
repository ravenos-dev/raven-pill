// The library build. Consumers pull this repo in as a git submodule (e.g. at libs/raven-pill) and either
// includeBuild() it (recommended, see README) or include() the pill/ module directory under their own plugins.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    // Same AGP and Kotlin as the other Raven OS libraries (raven-motion, material-mascot): AGP refuses two versions
    // of itself in one composite build.
    plugins {
        id("com.android.library") version "8.11.1"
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

rootProject.name = "raven-pill"

include(":pill")
