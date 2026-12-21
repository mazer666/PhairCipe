// The Android application: the Compose interface, the access to the assets,
// the PDF writer and the share intents. Every recipe rule lives in :core.
//
// The app declares no permission of the system. It reads its own assets, keeps
// its state in the app sandbox and shares files through a FileProvider — see
// PRIVACY.md. What libraries add while the app is built is checked on the APK
// by scripts/check-apk.sh.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.phaircipe"
    // The libraries of the Compose BOM need the API level 37.1 or newer, and
    // the app targets API level 37 as well (see docs/adr/ADR-0004).
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "com.phaircipe"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // Shrinking is not enabled: the release build was not measured yet,
            // and an unmeasured optimisation is a guess (docs/quality/QUALITY.md).
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    androidResources {
        // The photos are WebP and already compressed: deflating them again
        // costs build time and gains nothing.
        noCompress += "webp"
    }

    lint {
        abortOnError = true
        warningsAsErrors = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(project(":core"))

    implementation(libs.androidx.core.ktx)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.datastore.preferences)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.compose)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
