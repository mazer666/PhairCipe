# Acceptance Criteria

Every criterion is measurable, has a command or a step that verifies it, and a
condition that says when it passes. The state of the criteria is recorded in
[`../acceptance/M1-ACCEPTANCE.md`](../acceptance/M1-ACCEPTANCE.md); this page
says what "passed" means.

A criterion that could not be verified is **not** passed. It is written as
"not measured", with the command that would measure it.

---

## Functional

| ID | Criterion | How to verify | Pass condition |
|---|---|---|---|
| AC-01 | The dataset in the assets is complete and valid. | `python3 scripts/check-dataset.py` | 843 recipes, 843 photos, 0 problems. |
| AC-02 | The rules of the web app were ported without a change of behaviour. | `./gradlew :core:test` | The tests that carry expected values from the TypeScript original are green. |
| AC-03 | The recipe of the day is stable and rerolls. | `./gradlew :core:test --tests '*DailyRecipePickerTest'` and `./gradlew :app:testDebugUnitTest --tests '*RecipesControllerTest'` | The index of a fixed date equals the expected value; a reroll stores another recipe for the same date. |
| AC-04 | The filter and the list cannot disagree. | `./gradlew :app:testDebugUnitTest --tests '*RecipesUiStateTest'` | The visible list equals the filter applied to the dataset; a region, a category or a tag the selection does not offer is dropped. |
| AC-05 | The state survives a restart. | `./gradlew :core:test --tests '*CookingStateCodecTest'`; on a device: check a step, kill the app, open it again | The encoded state decodes to the same value; on a device the step is still checked. |
| AC-06 | A dataset that breaks a rule shows an error instead of a list. | `./gradlew :core:test --tests '*RecipeDatasetParserTest'` | Every broken rule throws a `DatasetException` that names the recipe and the rule. |
| AC-07 | The PDF of a recipe is complete. | On a device: save a recipe as PDF and open it | Title, photo, ingredients in two columns, numbered steps with the ingredients emphasised, the sides when they are switched on, and the footer with the address and the page number; a document with more than one page numbers every page "Seite i von n". |
| AC-08 | The share menu hands over what it promises. | On a device: use every entry of the share menu | The share sheet opens with the text, the photo or the PDF; the mail app opens with subject and text; the clipboard holds the text. |

## Technical

| ID | Criterion | How to verify | Pass condition |
|---|---|---|---|
| AC-09 | No source file is too long. | `./scripts/check-file-size.sh --strict` | 0 errors. |
| AC-10 | Every class is documented. | `python3 scripts/check-kdoc-headers.py` | 0 missing headers. |
| AC-11 | The translation is complete. | `python3 scripts/check-strings.py` | 0 problems; every string used in the code exists. |
| AC-12 | The unit tests are green. | `./gradlew :core:test :app:testDebugUnitTest` | 0 failures, 0 errors. |
| AC-13 | Android Lint is clean. | `./gradlew :app:lintDebug` | The task succeeds; warnings are errors. |
| AC-14 | The debug APK builds. | `./gradlew :app:assembleDebug` | The task succeeds. |
| AC-15 | Every dependency is documented. | `./scripts/check-dependencies.sh` | 0 problems. |
| AC-16 | No secret is in the repository. | `./scripts/check-secrets.sh` | 0 findings. |
| AC-17 | Every link of the documentation resolves. | `python3 scripts/check-docs-links.py` | 0 broken links. |
| AC-27 | No test of the run is skipped. | `python3 scripts/check-test-reports.py` | 0 skipped tests in the reports of the run. |
| AC-28 | The APK contains the data it promises. | `./scripts/check-apk.sh` | `assets/data/recipes.json` is in the APK, and it holds one photo per recipe. |

## Security and privacy

| ID | Criterion | How to verify | Pass condition |
|---|---|---|---|
| AC-18 | The app uses no permission of the system. | `./scripts/check-privacy.sh` for the sources; `./scripts/check-apk.sh` for the built APK | The manifest declares none; `aapt2 dump permissions` of the APK shows only the entries of `scripts/allowlists/permissions.txt`. |
| AC-19 | No source uses a network API. | `./scripts/check-privacy.sh` | 0 problems; the only address in the code is the allow-listed one. |
| AC-20 | A photo name cannot leave the photo directory. | `./gradlew :core:test --tests '*RecipeDatasetParserTest'` | A name with a path or without `.webp` is rejected. |
| AC-21 | The FileProvider is not exported. | `./scripts/check-privacy.sh`; the manifest | `android:exported="false"`. |
| AC-29 | The built APK exports nothing but what the allow list names. | `./scripts/check-apk.sh` | Every exported component of the APK is in `scripts/allowlists/exported-components.txt`. |

## Usability and accessibility

| ID | Criterion | How to verify | Pass condition |
|---|---|---|---|
| AC-22 | Every control without a visible text has a content description. | Android Lint; on a device with a screen reader | The stepper buttons, the side links and the toggles are announced. |
| AC-23 | The interface follows the system language and the system theme. | On a device: switch to German and to the dark theme | Every label is German; the interface is readable in both themes. |
| AC-24 | A failed load says what happened and offers a way out. | On a device: replace the dataset by a broken one, or read the code of `HomeScreen` | The message of the parser is shown, and "Try again" reads the dataset again. |

## Not verifiable here

| ID | Criterion | Why |
|---|---|---|
| AC-25 | The app runs on a phone. | No device or emulator in the build environment. Every criterion that needs one is "not measured". |
| AC-26 | The release build is shrunk and signed. | R8 was not measured; a release key does not exist yet. |
