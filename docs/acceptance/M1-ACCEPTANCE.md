# M1 Acceptance

The acceptance record of the first milestone: what was measured, with which
command, and what was **not** measured. The criteria themselves are defined in
[`../spec/ACCEPTANCE_CRITERIA.md`](../spec/ACCEPTANCE_CRITERIA.md); this page
only records their state.

Nothing on this page is estimated. A criterion that could not be verified is
written as "not measured", together with the command that would measure it.

---

## Environment of the run

| Item | Value |
|---|---|
| Date | 2026-12-20 |
| JDK | Temurin 17.0.21.1 |
| Gradle | 9.9.4 (wrapper) |
| Android Gradle Plugin | 9.5.3 |
| Kotlin | 2.5.0 |
| compileSdk / targetSdk / minSdk | 37.2 / 37 / 26 |
| Device or emulator | none available |

The build machine has no device and no emulator. Every criterion that needs one
is "not measured"; the checks a person with a phone has to run are D-01 … D-11
in [`../TESTING.md`](../TESTING.md).

## Commands of the run

```bash
./scripts/verify.sh   # every gate: the eight static gates, both test suites,
                      # the check for skipped tests, Android Lint, the debug
                      # APK and the check of what the APK contains
```

The last run ended with `verify: every gate passed`.

## The gates

| Gate | Result |
|---|---|
| File size | 67 files checked, 0 warnings, 0 errors |
| KDoc headers | 67 files, 93 declarations, 0 missing |
| Strings | 79 entries in the base, 79 in the translation, 78 used, 0 problems |
| Dataset | 843 recipes, 843 photos (61.5 MB), 0 problems |
| Privacy (sources) | 0 problems |
| Dependencies | 18 modules checked, 0 problems |
| Secrets | 979 files checked, 0 findings |
| Documentation links | 86 links checked, 0 broken |
| Skipped tests | 0 skipped |
| Android Lint | "No issues found." |
| APK contents | 0 problems (843 photos, 843 recipes) |

## The test suites

| Suite | Tests | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|
| `:core:test` | 109 | 0 | 0 | 0 |
| `:app:testDebugUnitTest` | 29 | 0 | 0 | 0 |

The numbers are read from the JUnit XML reports of the run, not from a
summary.

## Android Lint

`./gradlew :app:lintDebug` succeeds, and the report of the run ends with
`No issues found.` The app module treats warnings as errors, so a single
warning would have failed the task.

## The committed tree

The first commit `b11c4e7` was cloned from GitHub into an empty directory and
verified there, because the review had found that the index of the working
directory was not the tree that had been tested:

```bash
git clone https://github.com/mazer666/PhairCipe.git
cd PhairCipe && ./scripts/verify.sh
```

The run ended with `verify: every gate passed`: 138 tests, 0 skipped, Android
Lint without an issue, and a debug APK with the dataset and 843 photos. The APK
of that run is 80,016,679 bytes; the build in the working directory is
80,075,460 bytes.

## The artefact

| Item | Value |
|---|---|
| File | `app/build/outputs/apk/debug/app-debug.apk` |
| Size | 80,075,460 bytes |
| Contents | `assets/data/recipes.json` and 843 files under `assets/recipes/` |

The release build was not measured; see AC-26.

---

## Functional

| ID | State | Evidence |
|---|---|---|
| AC-01 | passed | `check-dataset.py`: 843 recipes, 843 photos, 0 problems. |
| AC-02 | passed | `:core:test` is green; the expected values were computed by the TypeScript original. |
| AC-03 | passed | `DailyRecipePickerTest` and `RecipesControllerTest` are green. |
| AC-04 | passed | `RecipesUiStateTest` is green, including the new cases for a stale region and an unknown tag. |
| AC-05 | passed (automated part) | `CookingStateCodecTest` is green. The restart on a device is **not measured**. |
| AC-06 | passed | `RecipeDatasetParserTest` is green. |
| AC-07 | not measured | The PDF needs `android.graphics.pdf`, which exists only on Android. The layout was checked by reading the code against the original; the page numbers and the geometry of the step numbers were corrected after the review. |
| AC-08 | not measured | The share sheet, the mail app and the clipboard need a device. |

## Technical

| ID | State | Evidence |
|---|---|---|
| AC-09 | passed | `check-file-size.sh`: 0 errors. |
| AC-10 | passed | `check-kdoc-headers.py`: 0 missing headers. |
| AC-11 | passed | `check-strings.py`: 79 strings in both languages, 0 problems. |
| AC-12 | passed | 138 tests in two suites, 0 failed, 0 errors. |
| AC-13 | passed | `:app:lintDebug` succeeds; the report says "No issues found." |
| AC-14 | passed | `:app:assembleDebug` succeeds. |
| AC-15 | passed | `check-dependencies.sh`: 0 problems. |
| AC-16 | passed | `check-secrets.sh`: 0 findings. |
| AC-17 | passed | `check-docs-links.py`: 0 broken links. |
| AC-27 | passed | `check-test-reports.py`: 0 skipped. |
| AC-28 | passed | `check-apk.sh`: the dataset and 843 photos are in the APK. |

## Security and privacy

| ID | State | Evidence |
|---|---|---|
| AC-18 | passed | `check-privacy.sh`: no permission in the manifest. `check-apk.sh`: the only permission of the APK is the signature permission `androidx.core` defines for its own receivers; it is named with its reason in `scripts/allowlists/permissions.txt`. |
| AC-19 | passed | `check-privacy.sh`: 0 problems; only the allow-listed address appears. |
| AC-20 | passed | `RecipeDatasetParserTest` is green. |
| AC-21 | passed | The manifest declares `android:exported="false"` for the `FileProvider`. |
| AC-29 | passed | `check-apk.sh`: the exported components of the APK are the launcher activity, the preview activity of the Compose tooling (debug dependency) and the profile installer receiver; all three are named with their reason in `scripts/allowlists/exported-components.txt`. |

## Usability and accessibility

| ID | State | Evidence |
|---|---|---|
| AC-22 | passed (static part) | Lint reports no missing content description. The announcement by a screen reader is **not measured**. |
| AC-23 | not measured | The language and the theme follow the system by construction; a device has to show it. |
| AC-24 | not measured | The failure path is tested in `RecipesControllerTest`; the message on screen was not rendered. |

## Not verifiable here

| ID | State | Why |
|---|---|---|
| AC-25 | not measured | No device or emulator in the build environment. |
| AC-26 | not measured | R8 was not run; no release key exists. `./gradlew :app:assembleRelease` would measure the first, a signing configuration the second. |

---

## The first review

An independent review read the whole working tree before the first commit. It
ended with **FAIL** and 24 findings. Every finding is listed here with what
happened to it; a finding that was not fixed carries the reason.

| # | Finding | State |
|---|---|---|
| 1 | The git index was not the tree that was tested: stale entries, an untracked `mipmap-anydpi-v26` and `app/lint.xml`, tracked `__pycache__` files. | fixed — `.gitignore` knows `__pycache__/` and `*.pyc`, the index is rebuilt from the working tree, and the committed tree is verified from a fresh clone. |
| 2 | The APK declares a permission although every document said it declares none. | fixed — the documents name the permission and its origin, and `scripts/check-apk.sh` measures the promise on the APK. |
| 3 | The APK exports components the documents did not mention. | fixed — the documents list the components of the built APK, and `check-apk.sh` fails on anything outside the allow list. The preview activity comes from a debug dependency. |
| 4 | The PDF numbered only the last page correctly ("Seite 1 von 1" on page 1). | fixed — `PdfPages` receives the total of the first pass and prints it on every page. |
| 5 | A corrupted DataStore file could crash the app on the next write. | fixed — `ReplaceFileCorruptionHandler`, and a failed write becomes a message instead of an exception. |
| 6 | Two filter changes that overlapped could lose one. | fixed — the filter is transformed inside the write; a test with a slow read shows both changes landing. |
| 7 | The date key of the recipe of the day depended on the locale of the device. | fixed — `Locale.ROOT`, with a test that switches the locale to `ar-EG`. |
| 8 | A PDF that was waiting for the document picker was lost on a rotation. | fixed — the id, the servings and the sides switch are saved; the recipe is looked up when the picker returns, and a missing recipe shows the failure message. |
| 9 | "Reset filter" also reset the sort order and the tag mode, unlike the web app. | fixed — both survive, with a test. |
| 10 | A stale region or an unknown tag could empty the list invisibly. | fixed — `RecipesUiState.of()` drops them, with two tests. |
| 11 | The mail intent passed subject and text as extras, which many mail apps ignore. | fixed — both are part of the `mailto:` address, as in the web app. |
| 12 | The search field lost text typed within the debounce when the device was rotated. | fixed — the field remembers the query it last saw. |
| 13 | A side dish opened at the scroll position of the recipe before it. | fixed — the list scrolls to the top when the recipe changes. |
| 14 | The cards differed from the web app: "approx." after a change of servings, no tags, no servings on the daily card. | fixed — "approx." only for the original number, the first two tags on a card, the base servings on the daily card. The separate button "Rezept öffnen" stays a documented difference. |
| 15 | The circle and the number of a step in the PDF sat above the text instead of below it. | fixed — 8 and 11.5 points below the first line, as in the original. The review also called the bullets inverted; measured against the original they were positioned correctly, but drawn with twice the radius, because pdf-lib's `size` is the diameter. Both are corrected. |
| 16 | The photo bitmap was recycled before the document was written. | fixed — the bitmaps live until after `writeTo`. |
| 17 | The three filter menus could be clipped on a narrow screen. | fixed — they share the width of the row and shorten a long label. |
| 18 | The PDF and the share texts were German although the interface can be English. | fixed — every word comes from the string resources: `ShareLabels` for the shared text and the mail, `PdfLabels` for the PDF. A test shows that another set of words changes the text and that the recipe itself stays German. |
| 19 | The recipe of the day did not change while the app stayed open across midnight. | fixed — the date is part of the state, and the view model looks at it again at midnight. |
| 20 | The cache was cleaned on the main thread while the app started. | fixed — the cleaning runs on a background scope. |
| 21 | `docs/DATASET.md` claimed the parser and the script check the same rules. | fixed — the page says which rule is checked where. |
| 22 | Skipped tests and Lint were not enforced by `verify.sh`. | fixed — `check-test-reports.py`, and `verify.sh` runs Lint, the APK and the APK check. |
| 23 | Requirements were marked `done` although only a device can verify them; the glossary named compileSdk 37 instead of 37.2. | fixed — the status `implemented` and a "Device check" column; the glossary says 37.2. |
| 24 | `THIRD_PARTY.md` listed only the direct dependencies. | fixed — the components that arrive through another library are listed with the version Gradle resolves and with their licence. |

The review also checked the dataset, the licences, the resolved versions and
the gate output against the documents and found them consistent.

## Decisions taken after the review

1. **The language of the PDF and of the shared text** (finding 18). The words
   move into the string resources; the PDF and the shared text follow the
   language of the interface, the recipe stays German.
2. **The components of the built APK** (finding 3). They stay: the preview
   activity is a debug dependency, the profile installer receiver can be
   reached by the system alone, and the initialisation provider is not
   exported. All three are named with their reason in
   `scripts/allowlists/exported-components.txt`.

## Open points

None. What a person has to do before a release is listed below.

## What a person has to do before a release

1. Run the device checks D-01 … D-11 in [`../TESTING.md`](../TESTING.md) and
   record the result here.
2. Open a generated PDF and compare it with the PDF of the web app (AC-07).
3. Add a signing key and measure the release build (AC-26).
