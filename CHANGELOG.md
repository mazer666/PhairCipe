# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

Nothing yet.

## [0.1.0] — 2026-12-20

The first version: the whole recipe collection, offline, on Android.

### Added

- The dataset of Discophery as assets: 843 recipes and 843 photos.
- The recipe of the day, with the same hash as the web app, and "Roll again".
- The list with search, collection, region, category, tags (any or all) and
  two sort orders.
- The detail view with the number of servings, checkable ingredients and
  steps, side dishes that link to their own recipe, "Used in", the notes on
  the data and the source.
- A PDF in A4 for every recipe, saved through the document picker.
- The share menu: text, mail, clipboard, photo and PDF.
- The interface in English and German; the PDF and the shared text follow
  the language of the interface, the recipes stay German.
- The gates in `scripts/` and the pipeline in
  `.github/workflows/ci.yml`.

### Known limitations

- Nothing was run on a device or an emulator; see
  [`docs/acceptance/M1-ACCEPTANCE.md`](docs/acceptance/M1-ACCEPTANCE.md).
- The address in the PDF footer is text, not a link.
- The release build is not shrunk.

[Unreleased]: https://github.com/mazer666/PhairCipe/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/mazer666/PhairCipe/releases/tag/v0.1.0
