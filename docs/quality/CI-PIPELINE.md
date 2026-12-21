# CI Pipeline

The pipeline is [`../../.github/workflows/ci.yml`](../../.github/workflows/ci.yml).
It runs on every push to `main`, on every pull request and on demand.

## The job

| Step | Command | Leaves behind |
|---|---|---|
| Check out | `actions/checkout@v4` | — |
| Java 17 | `actions/setup-java@v4` (Temurin) | — |
| Android platform | `sdkmanager --install "platforms;android-37.2" "build-tools;37.0.0"` | — |
| Gradle | `gradle/actions/setup-gradle@v4` | The Gradle cache of the runner |
| Every gate | `./scripts/verify.sh` | The output of every gate, the test reports, the lint report and the APK |
| Artefact | `actions/upload-artifact@v4` | `phaircipe-debug-apk`, kept for 14 days |

The pipeline runs exactly the command a contributor runs before a commit. The
steps inside it are the ones the script documents: the eight static gates, the
unit tests, the check for skipped tests, Android Lint, the debug APK and the
check of what the APK really contains.

The runner image ships the Android SDK; the platform and the build tools are
installed explicitly, so the build does not depend on what the image happens to
contain.

## What the pipeline does not do

- It does not run instrumented tests or UI tests — there is no device.
- It does not build a release APK; there is no signing key.
- It does not publish anything. The artefact is the debug APK of the run.

## How a gate is proven to work

A gate that cannot fail is not a gate. Every script in `scripts/` has a
documented exit code, and each one was run against a violation while it was
written: a file above the limit, a class without a header, a missing
translation, a broken dataset rule, a permission in the manifest, an
undocumented module, a token in a file, a broken link. The first run of the
gates in this repository found 19 missing KDoc headers, one address that was
not on the allow list and one local configuration file — all of them were
fixed, none of them by weakening the gate.

The two gates that were added after the first review were proven the same way:
`scripts/check-test-reports.py` fails when a report contains a skipped test,
and `scripts/check-apk.sh` fails for a permission or an exported component
that is not named in `scripts/allowlists/`. Both were added because the
review found a claim in the documentation that the existing gates did not
check — a skipped test, and a permission that a library adds while the app is
built.
