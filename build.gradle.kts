// Root build file: the plugins are declared here and applied in the modules.
//
// Android Gradle Plugin 9 compiles Kotlin itself ("built-in Kotlin"), so the app
// module does not apply the Kotlin Android plugin. The Kotlin version of the
// whole build is the one of the plugin aliases below: Gradle aligns the Kotlin
// Gradle plugin of the app module to that version.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.compiler) apply false
}
