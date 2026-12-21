# Third-Party Components

PhairCipe uses the following components. Every version is declared once, in
[`gradle/libs.versions.toml`](gradle/libs.versions.toml);
`scripts/check-dependencies.sh` fails the build when a module of the catalog
is missing from this page.

## Libraries

| Component | Version | Licence | Why it is used |
|---|---|---|---|
| `androidx.core:core-ktx` | 1.20.0 | Apache-2.0 | The `FileProvider` that hands a shared file to another app. |
| `androidx.compose:compose-bom` | 2026.12.00 | Apache-2.0 | One version for every Compose artefact. |
| `androidx.compose.ui:ui` | 1.13.1 | Apache-2.0 | The Compose runtime and the basic drawing. |
| `androidx.compose.ui:ui-graphics` | 1.13.1 | Apache-2.0 | The graphics types of Compose. |
| `androidx.compose.ui:ui-tooling` | 1.13.1 | Apache-2.0 | The preview tooling, in debug builds only. |
| `androidx.compose.ui:ui-tooling-preview` | 1.13.1 | Apache-2.0 | The annotations of the preview tooling. |
| `androidx.compose.material3:material3` | 1.5.0 | Apache-2.0 | The Material 3 components and the theme. |
| `androidx.compose.material:material-icons-core` | 1.7.8 | Apache-2.0 | The icons of the interface. |
| `androidx.activity:activity-compose` | 1.13.1 | Apache-2.0 | The host activity and the back handler of Compose. |
| `androidx.lifecycle:lifecycle-viewmodel-compose` | 2.11.1 | Apache-2.0 | The view model that survives a rotation. |
| `androidx.lifecycle:lifecycle-runtime-compose` | 2.11.1 | Apache-2.0 | Collecting the state only while a screen is visible. |
| `androidx.datastore:datastore-preferences` | 1.3.0 | Apache-2.0 | The state of the app on the device. |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | 1.13.0 | Apache-2.0 | Reading the dataset and writing the state. |
| `org.jetbrains.kotlinx:kotlinx-coroutines-core` | 1.11.0 | Apache-2.0 | The flows of the state. |
| `org.jetbrains.kotlinx:kotlinx-coroutines-android` | 1.11.0 | Apache-2.0 | The coroutine dispatcher of Android. |
| `org.jetbrains.kotlinx:kotlinx-coroutines-test` | 1.11.0 | Apache-2.0 | The test dispatcher of the unit tests. |
| `io.coil-kt.coil3:coil-compose` | 3.7.0 | Apache-2.0 | Showing the photos from the assets, with a memory cache and downsampling. |
| `junit:junit` | 4.13.2 | EPL-1.0 | The unit tests. |

## Components that arrive through another library

These artefacts are not declared in the version catalog; they come with a
library the app uses. They are listed because some of them add a component or
a permission to the built APK — see
[`docs/security/PERMISSIONS.md`](docs/security/PERMISSIONS.md) — and because a
licence has to be named for everything that is shipped. The versions are the
ones Gradle resolves for `debugRuntimeClasspath`
(`./gradlew :app:dependencies --configuration debugRuntimeClasspath`).

| Component | Version | Licence | What it adds to the app |
|---|---|---|---|
| `androidx.startup:startup-runtime` | 1.1.1 | Apache-2.0 | The `InitializationProvider` that starts the initialisers below. |
| `androidx.emoji2:emoji2` | 1.7.0 | Apache-2.0 | The emoji font initialiser. |
| `androidx.profileinstaller:profileinstaller` | 1.4.1 | Apache-2.0 | `ProfileInstallReceiver`, which installs the baseline profile; only the system can reach it. |
| `androidx.window:window` | 1.5.0 | Apache-2.0 | The optional `uses-library` entries for the window extensions of the device. |
| `androidx.savedstate:savedstate` | 1.5.0 | Apache-2.0 | The saved state of an activity. |
| `androidx.tracing:tracing` | 2.0.1 | Apache-2.0 | The trace sections of the AndroidX libraries. |
| `androidx.arch.core:core-runtime` | 2.2.0 | Apache-2.0 | The lifecycle helpers of the AndroidX libraries. |
| `androidx.annotation:annotation` | 1.11.0 | Apache-2.0 | The annotations of the AndroidX libraries. |
| `androidx.collection:collection` | 1.6.0 | Apache-2.0 | The collection types of the AndroidX libraries. |
| `com.squareup.okio:okio` | 3.18.2 | Apache-2.0 | The file access of Coil. |

None of them is an analytics, networking or advertising library.

## Build tools

| Component | Version | Licence |
|---|---|---|
| Android Gradle Plugin `com.android.application` | 9.5.3 | Apache-2.0 |
| Kotlin Gradle Plugin (`jvm`, `serialization`, `compose`) | 2.5.0 | Apache-2.0 |
| Gradle | 9.9.4 | Apache-2.0 |
| Android SDK Platform 37.2, Build-Tools 37.0.0 | — | Android SDK licence |

## Data

| Component | Origin | Licence |
|---|---|---|
| The recipes (`recipes.json`) | [mazer666/discophery](https://github.com/mazer666/discophery), `public/data/recipes.json` | MIT |
| The photos (843 WebP files) | [mazer666/discophery](https://github.com/mazer666/discophery), `public/recipes/` | MIT |

The photos are AI-generated; every recipe of the dataset is marked as such.
The dataset is a snapshot; [`docs/DATASET.md`](docs/DATASET.md) says how it is
updated and which revision it came from.
