# Quality

## The model

Six dimensions. Each has a gate that measures it, a state today and a target.

| Dimension | What it means | Gate | State | Target |
|---|---|---|---|---|
| **Correctness** | The rules of the product behave as the web app does. | `:core:test` | 108 tests, 0 failed | Every rule has a test with an independently computed expected value. |
| **Behaviour** | The app does what the user asks. | `:app:testDebugUnitTest` | 29 tests, 0 failed | Every action of the controller is tested. |
| **Code quality** | The code can be read, reviewed and changed. | `check-file-size.sh`, `check-kdoc-headers.py` | 0 violations | No file above 400 lines, every class documented. |
| **Security and privacy** | The app asks for nothing and sends nothing. | `check-privacy.sh`, `check-secrets.sh` | 0 problems | No permission, no network API, no secret. |
| **Data** | The shipped dataset is complete and valid. | `check-dataset.py`, `ShippedDatasetTest` | 843 recipes, 843 photos, 0 problems | The same rules in the script and in the app. |
| **Documentation** | The documents are true and complete. | `check-docs-links.py`, `check-strings.py` | 0 broken links, 0 string problems | Every document is updated in the same change. |
| **The built app** | The APK contains what the documents promise. | `check-apk.sh` | 0 problems | No permission and no exported component outside `scripts/allowlists/`. |

## What is not measured

| Dimension | Why | What would measure it |
|---|---|---|
| The interface on a device | No device or emulator in the build environment. | The device checks D-01 … D-10 in [`../TESTING.md`](../TESTING.md). |
| The PDF | `android.graphics.pdf` exists only on Android. | AC-07 in [`../spec/ACCEPTANCE_CRITERIA.md`](../spec/ACCEPTANCE_CRITERIA.md). |
| Start-up time, memory, scroll performance | No device. | A profile build on a phone. |
| The release build | R8 was not measured. | `./gradlew :app:assembleRelease` with a signing key. |

An unmeasured dimension is written as unmeasured. It is not estimated, and a
gate is not weakened to make a number look better.

## Severity

A finding is graded when it is found, so that "open" is not a fog.

| Grade | Meaning | Consequence |
|---|---|---|
| S0 | The app does not build, or loses data. | Blocks everything. |
| S1 | A rule of the product is wrong, or the privacy promise is broken. | Blocks the merge. |
| S2 | A feature does not work on a device. | Blocks a release. |
| S3 | A quality gate is violated, or a document is wrong. | Has to be fixed before the next milestone. |
| S4 | A cosmetic or editorial issue. | May stay open, with an owner. |

## The gates

| Gate | Script | Fails the build when |
|---|---|---|
| File size | `scripts/check-file-size.sh` | A source file is longer than 550 lines (400 with `--strict`). |
| KDoc headers | `scripts/check-kdoc-headers.py` | A class has no KDoc header. |
| Strings | `scripts/check-strings.py` | A string is missing in a language, a placeholder differs, or a used string is undefined. |
| Dataset | `scripts/check-dataset.py` | The dataset breaks a rule the app relies on. |
| Privacy | `scripts/check-privacy.sh` | A permission, a network API or an unknown address appears. |
| Dependencies | `scripts/check-dependencies.sh` | A module is not documented, or a build file names a module or a version. |
| Secrets | `scripts/check-secrets.sh` | A credential file or a token pattern is tracked. |
| Documentation links | `scripts/check-docs-links.py` | A relative link points to a file that does not exist. |
| Tests | `./gradlew :core:test :app:testDebugUnitTest` | A test fails. |
| Skipped tests | `scripts/check-test-reports.py` | A test of the run is skipped. |
| Lint | `./gradlew :app:lintDebug` | Android Lint reports a warning; warnings are errors. |
| APK contents | `scripts/check-apk.sh` | The built APK declares or uses a permission, or exports a component, that is not in `scripts/allowlists/`; or it lacks the dataset or a photo. |

`./scripts/verify.sh` runs every gate of this table: the eight static gates,
both test suites, the check for skipped tests, Android Lint, the debug APK and
the check of what the APK contains.

## Review

A change is read by someone who did not write it before it is merged. The
review looks at the rules in [`../../AGENTS.md`](../../AGENTS.md), at the
tests, and at whether the documentation of the change is in the same commit.
The findings of the first review are recorded in
[`../acceptance/M1-ACCEPTANCE.md`](../acceptance/M1-ACCEPTANCE.md).
