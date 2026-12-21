# ADR-0005 — The dataset is a snapshot in the assets; code and data have different licences

**Status:** accepted · **Date:** 2026-12-20

## Context

The recipes and the photos come from Discophery, which publishes them under
the MIT licence. PhairCipe is an offline app: it has to carry the data with
it. The source code of PhairCipe is licensed under the AGPL-3.0.

## Decision

- The dataset is a **snapshot**: `recipes.json` and the 843 photos are copied
  into `app/src/main/assets` by `scripts/sync-dataset.sh`.
- The **code** is AGPL-3.0-or-later.
- The **data** stays under the MIT licence of Discophery; `THIRD_PARTY.md`
  names the origin, the revision and the licence.

## Why

- An offline app cannot fetch the data, so the data has to be inside the APK.
  61.5 MB of photos are acceptable for a recipe collection.
- A snapshot is reproducible: the assets can always be traced to a revision of
  Discophery, and `scripts/check-dataset.py` proves that the copy is complete.
- The AGPL covers the code. It does not take the MIT-licensed data away from
  its author; the attribution is in `THIRD_PARTY.md` and in the README.

## What it rules out

- Downloading the dataset at the first start. It would break NFR-02 (no
  network) and make the app unusable offline.
- A bundled database (Room, SQLite). The data is read-only and small enough to
  keep as JSON in memory; a database would add a dependency and a migration
  story for nothing.

## Consequences

- The APK is large (77 MB as a debug build). The photos are stored
  uncompressed, because they are WebP already.
- Updating the collection means running the sync script, re-running the gates
  and updating `docs/DATASET.md` and the changelog.
