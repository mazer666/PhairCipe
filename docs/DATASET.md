# The Dataset

## Where it comes from

The recipes and the photos are a snapshot of the recipe part of
[Discophery](https://github.com/mazer666/discophery).

| | |
|---|---|
| Source repository | `mazer666/discophery` |
| Revision | `2ea899efc014e00794eea284f0d19771c3697aab` (2026-12-11) |
| File | `public/data/recipes.json` → `app/src/main/assets/data/recipes.json` |
| Photos | `public/recipes/*.webp` → `app/src/main/assets/recipes/*.webp` |
| Licence of the data | MIT (see [`../THIRD_PARTY.md`](../THIRD_PARTY.md)) |

The export itself says `version: 1`, `generated: 2026-12-05`,
`source: Meine_Rezeptsammlung_2026.pdf`, `counts.total: 843`.

| Collection | Recipes |
|---|---:|
| Europa | 312 |
| Asien | 214 |
| Nordamerika | 117 |
| Lateinamerika | 42 |
| Klassiker | 41 |
| US-Klassiker | 40 |
| Einzelrezepte | 26 |
| Afrika | 22 |
| Australien | 18 |
| Naher Osten | 11 |

## The rules the app relies on

The parser of the app (`RecipeDatasetParser`) checks the rules the app needs
in order to show a dataset without crashing and without showing a lie:

- every id is a slug of lower-case letters, digits and hyphens, and unique;
- every recipe has a title, at least one serving, an ingredient and a step;
- every quantity is a finite number that is not negative;
- every photo name is a plain `.webp` file name, so that it can never leave
  the photo directory.

`scripts/check-dataset.py` and `ShippedDatasetTest` check these rules as
well, and in addition the ones that need the files of the repository:

- `counts.total` equals the number of recipes;
- every photo file exists;
- no photo is left over from an earlier dataset.

A dataset that breaks a rule of the parser shows an error in the app instead of
a list; a dataset that breaks one of the additional rules fails the gate.

## How it is updated

```bash
./scripts/sync-dataset.sh /path/to/discophery
```

The script copies the export and the photos, removes photos the new export
does not use, and runs the dataset check. The photos are stored uncompressed
in the APK (`noCompress += "webp"`): they are already compressed, and
deflating them again costs build time and gains nothing.

After a sync, three things have to be true before the change is merged:

1. `./scripts/verify.sh` is green.
2. `ShippedDatasetTest` — the test that reads the real assets — is green.
3. This page names the new revision, and the changelog has an entry.

## What is not in the dataset

- No personal data. The recipes come from the author's own collection and
  from a PDF of that collection; the source of a recipe is shown in the
  detail view when the export names one.
- The photos are AI-generated; every recipe of this export is marked
  `imageSource: ai`, and the detail view and the PDF say so.
