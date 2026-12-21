# PhairCipe

An offline recipe app for Android. PhairCipe shows the recipe collection of
[Discophery](https://github.com/mazer666/discophery) — 843 recipes with their
photos — on a phone or a tablet, without a network connection, without an
account and without asking for a permission.

The app is the Android counterpart of the recipe part of the Discophery web
app: the same dataset, the same rules for quantities and search, the same
recipe of the day.

---

## What the app does

- **Recipe of the day** — the same recipe the web app suggests on the same day,
  with "Roll again" for another suggestion that is kept for the rest of the day.
- **List** — search, collection, region, category, tags (any or all), and the
  sort order by category or by title.
- **Detail** — the photo, the facts of the recipe, the number of servings with
  a stepper, checkable ingredients and steps, side dishes that link to their
  own recipe, "Used in" for an accessory, the notes on the data and the source.
- **PDF** — one page or more in A4, saved where the user picks a place.
- **Share** — the recipe as text, by mail, to the clipboard, as a photo or as
  a PDF, through the share sheet of the device.

Everything the app shows comes from the assets inside the APK. The app never
opens a connection.

## What the app does not do

- It does not load anything from the network, and it does not synchronise.
- It has no account, no telemetry and no analytics.
- It asks for no permission of the system — see [`docs/security/PERMISSIONS.md`](docs/security/PERMISSIONS.md).
- It does not add recipes. The collection is a snapshot; it is updated with
  [`scripts/sync-dataset.sh`](scripts/sync-dataset.sh).

## Requirements

| | |
|---|---|
| Android | 8.0 (API level 26) or newer |
| Storage | about 150 MB for the installed app (843 photos, 61.5 MB) |
| Permissions | none of the system |

## Install

There is no store release yet. The app is built from source:

```bash
git clone https://github.com/mazer666/PhairCipe.git
cd PhairCipe
./gradlew :app:assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

The debug APK of this repository is about 80 MB (80,016,679 bytes in the last
build from a fresh clone); the photos are stored uncompressed inside it.

## Verify

Every gate of the repository — the static gates, the unit tests, Android Lint,
the debug APK and the check of what the APK really contains:

```bash
./scripts/verify.sh
```

What the gates check and what they found is written in
[`docs/quality/QUALITY.md`](docs/quality/QUALITY.md) and
[`docs/acceptance/M1-ACCEPTANCE.md`](docs/acceptance/M1-ACCEPTANCE.md).

## Honest limitations

| Limitation | Reason |
|---|---|
| The app was not run on a device or an emulator | The build environment has no device. Every screen, the PDF and the share sheet are **not measured**; the logic behind them is tested on the JVM. |
| The address in the PDF footer is text, not a link | Android's `PdfDocument` cannot add a link annotation. |
| There is no entry for WhatsApp in the share menu | The share sheet of Android already lists every app that can take the text. |
| The release build is not shrunk | R8 was not measured, and an unmeasured optimisation is a guess. |
| The interface is English and German; the recipes are German | The recipes are German data. Collection and tag names stay German in every language; the PDF and the shared text follow the language of the interface. |

## Project layout

```
core/    the rules: model, search, filter, quantities, daily recipe, state
app/     the Android app: Compose screens, assets, PDF, share intents
scripts/ the gates, the dataset check and the dataset sync
docs/    requirements, architecture, decisions, acceptance, quality
```

The rules of the product live in `core`, which has no Android dependency and
is tested on the JVM. The app only shows what the core computes.

## Documentation

Start at [`docs/README.md`](docs/README.md). The rules for everyone who
changes this repository — human or agent — are in
[`AGENTS.md`](AGENTS.md) and [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md).

## Licence

The source code is licensed under the **GNU Affero General Public License,
version 3 or later** — see [`LICENSE`](LICENSE).

The recipe data and the photos come from
[Discophery](https://github.com/mazer666/discophery) and are licensed by their
author under the MIT licence — see [`THIRD_PARTY.md`](THIRD_PARTY.md).
