import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// No plugin versions and no version-catalog references on purpose: this file must also work when a consumer
// include()s the directory under its own AGP and Kotlin versions.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "dev.ravenos.pill"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }

    testOptions {
        // Robolectric renders the composables; it needs the merged manifest (ComponentActivity from ui-test-manifest).
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.10.00")
    implementation(composeBom)
    // The wrappers are thin layers over Material 3's own Button, AssistChip and TextField.
    api("androidx.compose.material3:material3")
    api("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation(composeBom)
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.compose.material:material-icons-core")
    // Same version as the Raven OS apps (ui-test alone asks for an older one).
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    // ComponentActivity for createComposeRule(). testImplementation, not debugImplementation: it is merged into both
    // unit-test variants' manifests (so :pill:build's testReleaseUnitTest runs too) and never into a consumer's app.
    testImplementation("androidx.compose.ui:ui-test-manifest")
}
