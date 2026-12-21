# ADR-0004 — compileSdk 37.2, targetSdk 37, minSdk 26

**Status:** accepted · **Date:** 2026-12-20

## Context

The Compose BOM of this project needs a `compileSdk` of API level 37.1 or
newer. Android Lint treats a `targetSdk` below the newest level as an error
when warnings are errors.

## Decision

- `minSdk = 26` (Android 8.0) — `java.time`, which the recipe of the day uses,
  is available from API 26 on.
- `compileSdk = 37` with `compileSdkMinor = 2` — the platform the libraries
  ask for.
- `targetSdk = 37` — the app follows the behaviour of the newest level.

## Why

The app uses no permission, no background service, no notification and no
storage access — exactly the areas where the behaviour changes of recent API
levels land. Targeting the newest level is therefore the honest choice, and it
keeps the lint gate clean without a suppression.

## What it rules out

- `targetSdk = 36` with a lint suppression for `OldTargetApi`. A suppression
  would be a gate weakened for convenience.
- `minSdk = 24`. It would need a desugaring of `java.time` for no gain: the
  oldest devices that matter for this app run API 26 or newer.

## Consequences

- The app was not run on a device, so the behaviour changes of API 37 are
  **not measured**. The device checks in [`../TESTING.md`](../TESTING.md) are
  the place where that is closed.
- A future Android version will make this decision stale; the same day the
  toolchain offers a newer platform, `compileSdk` and `targetSdk` move
  together, and this ADR is superseded.
