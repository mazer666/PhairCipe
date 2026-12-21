# Testing

## What runs where

| Suite | Command | What it covers |
|---|---|---|
| Core unit tests | `./gradlew :core:test` | Every rule of the product: quantities, search, filter, sort, the recipe of the day, highlighting, annotation, sides, share text, the parser, the state and its codec, and the shipped dataset. |
| App unit tests | `./gradlew :app:testDebugUnitTest` | The controller (navigation, filter, checking, servings, reroll, failure and reload) and the derived state. |
| Skipped tests | `python3 scripts/check-test-reports.py` | Reads the JUnit reports of the run: a skipped test fails the gate. |
| Android Lint | `./gradlew :app:lintDebug` | The whole app module; warnings are errors. |
| Debug APK | `./gradlew :app:assembleDebug` | The artefact that is installed on a phone. |
| APK contents | `./scripts/check-apk.sh` | The permissions and the exported components of the built APK, and the dataset inside it. |
| Static gates | `./scripts/verify.sh --skip-build` | File size, KDoc headers, strings, dataset, privacy, dependencies, secrets, documentation links. |
| Everything | `./scripts/verify.sh` | The static gates and everything above. |

Both test suites run on the JVM; no device or emulator is needed.

## The state today

| Suite | Tests | Failed | Skipped |
|---|---:|---:|---:|
| `:core:test` | 108 | 0 | 0 |
| `:app:testDebugUnitTest` | 29 | 0 | 0 |

The numbers are the ones of the last run in the build environment; the run
itself is recorded in
[`acceptance/M1-ACCEPTANCE.md`](acceptance/M1-ACCEPTANCE.md).

## How the expected values were obtained

The rules for quantities, search, filter, sort and the recipe of the day were
ported from the TypeScript of the Discophery web app. Their expected values
were **not** written by hand: the original functions were executed once, and
their results became the expected values of the Kotlin tests. A port that
behaves differently therefore fails, instead of agreeing with itself.

## What is not covered by an automated test

- **Every screen.** Compose UI tests need an emulator or a device; none was
  available. The screens are thin on purpose — they show the state and call
  the controller — but "thin" is not "verified".
- **The PDF.** The writer needs `android.graphics.pdf`, which exists only on
  Android. Its layout was checked by reading the code against the original,
  not by opening a generated file.
- **The share sheet, the mail app, the clipboard and the document picker.**
- **The photo loading.** Coil reads `file:///android_asset/recipes/<name>`
  with its `AssetUriFetcher`; that was verified by inspecting the library,
  not by rendering a photo.
- **The DataStore.** `DataStoreAppStateStore` is the only implementation
  that touches Android; the controller is tested against an in-memory store
  with the same interface.

## What a device has to show

These are the checks that a person with a phone or an emulator runs before a
release. None of them has been run.

| # | Check | Expected |
|---|---|---|
| D-01 | Install the debug APK on Android 8 or newer | The app starts and shows the recipe of the day |
| D-02 | Open the list, type a search, choose a collection, a region, a category, two tags | The list and the counters follow; "Reset filter" shows everything again |
| D-03 | Open a recipe, change the servings, check ingredients and steps, close and reopen the app | The quantities and the checks are still there |
| D-04 | Open a recipe with a side that is a recipe, tap the side, press back | The accessory opens at its top; back returns to the main dish; the label says "Back to …" |
| D-05 | "Save as PDF" | The document picker opens; the PDF has the title, the photo, the ingredients in two columns, the numbered steps and the footer; a recipe with more than one page shows "Seite 1 von 2" on the first page |
| D-06 | Share → photo, Share → PDF, Share → text, e-mail, copy | The share sheet opens with the right content; the mail app opens with subject and text; the clipboard holds the text |
| D-07 | Turn the device to landscape and back while a recipe is open, and while the document picker of a PDF is open | The same recipe is still open; the state is unchanged; the PDF is written into the chosen document |
| D-08 | Switch the system language to German | Every label is German; the recipe stays German |
| D-09 | Switch the system theme to dark | The interface is readable; the photos are unchanged |
| D-10 | Open the app in airplane mode | Everything works |
| D-11 | Rotate the device within 250 ms after typing into the search field | The typed text is still there and is applied to the list |

## Lint

```bash
./gradlew :app:lintDebug
```

The app module treats warnings as errors. The state of the last run is in
[`acceptance/M1-ACCEPTANCE.md`](acceptance/M1-ACCEPTANCE.md).
