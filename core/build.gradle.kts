// The core module: the pure recipe logic, without any Android dependency.
//
// WHY a separate module: the dataset parser, the filters, the amount
// formatting and the daily recipe have to be testable on any machine, without
// the Android SDK and without an emulator. The CI gate is `:core:test`.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

tasks.test {
    useJUnit()
    // The integrity test of the shipped dataset reads the assets of the app
    // module. The path is passed explicitly, so that the test never guesses it.
    systemProperty("phaircipe.assets.dir", rootProject.file("app/src/main/assets").absolutePath)
    testLogging {
        events("failed")
    }
}
