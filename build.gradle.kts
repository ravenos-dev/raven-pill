plugins {
    id("com.android.library") apply false
    id("org.jetbrains.kotlin.android") apply false
    id("org.jetbrains.kotlin.plugin.compose") apply false
}

// group + project name are the coordinates a composite build substitutes: a consumer that includeBuild()s this repo
// depends on "dev.ravenos.pill:pill". Set on subprojects only, so the root project never clashes with the module.
subprojects {
    group = "dev.ravenos.pill"
    version = "0.1.0"
}
