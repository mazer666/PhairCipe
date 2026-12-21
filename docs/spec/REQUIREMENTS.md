# Requirements

What the product must do. The IDs are used by the acceptance criteria, by the
tests and by the acceptance record. A requirement is changed here first, and
the code follows.

**Status** is one of

- `done` — implemented, and the check in "Verified by" ran and passed;
- `implemented` — implemented, but the only check that can show it needs a
  device;
- `open` — not implemented;
- `out of scope`.

**Device check** says whether a person with a phone has confirmed the
requirement as well: `not measured` means that nobody has, because the build
environment has no device. The state of every criterion is recorded in
[`../acceptance/M1-ACCEPTANCE.md`](../acceptance/M1-ACCEPTANCE.md).

---

## Functional requirements

| ID | Requirement | Priority | Status | Verified by | Device check |
|---|---|---|---|---|---|
| FR-01 | The app shows the whole dataset — 843 recipes with their photos — without a network connection. | must | done | `ShippedDatasetTest`, `scripts/check-dataset.py`, `scripts/check-apk.sh` | not measured |
| FR-02 | The recipe of the day is the same on every start on the same day, and the same recipe the web app shows. "Roll again" draws another recipe that is kept for the day. | must | done | `DailyRecipePickerTest`, `RecipesControllerTest` | — |
| FR-03 | The search finds a recipe by title, region, category, collection, tag and ingredient name; it ignores case, diacritics and "ß". | must | done | `TextNormalizerTest`, `RecipeSearchIndexTest`, `RecipeQueryTest` | — |
| FR-04 | The list can be restricted by collection, region, category and tags; several tags work as "any" or "all". A tag without a hit in the current selection is hidden. | must | done | `RecipeQueryTest`, `RecipesUiStateTest` | — |
| FR-05 | The list is sorted by collection, region, category and title, or alphabetically by title, with German collation. | must | done | `RecipeQueryTest` | — |
| FR-06 | The detail view shows the photo, the badges, the description, the facts, the tip, the servings, the ingredients, the steps, the sides, "Used in", the notes on the data and the source. | must | implemented | `RecipesUiStateTest` (the data) | not measured |
| FR-07 | The number of servings can be changed from 1 to 24; every quantity follows it; the recipe's own number can be restored. | must | done | `AmountFormatterTest`, `CookingStateTest`, `RecipesControllerTest` | not measured |
| FR-08 | Ingredients and steps can be checked; the checks survive closing the app. | must | done | `ProgressTrackerTest`, `CookingStateCodecTest`, `RecipesControllerTest` | not measured |
| FR-09 | A side that exists as a recipe is a link to it; an accessory shows the recipes that use it. | should | done | `SidesTest`, `RecipesUiStateTest` | not measured |
| FR-10 | A recipe can be saved as a PDF in A4. | must | implemented | — | not measured |
| FR-11 | A recipe can be shared as text, by mail, to the clipboard, as a photo and as a PDF. | must | implemented | `ShareTextTest` (the text) | not measured |
| FR-12 | The checked items, the servings, the filter and the recipe of the day survive a restart. | must | done | `CookingStateCodecTest`, `RecipesControllerTest` | not measured |
| FR-13 | The interface, the PDF and the shared text are English and German; the recipes stay German. | should | implemented | `scripts/check-strings.py` (the resources) | not measured |
| FR-14 | "Back" returns to the recipe the user came from, or to the list; the way back is shown as text. | should | implemented | `RecipesControllerTest` (the state) | not measured |

## Non-functional requirements

| ID | Requirement | Priority | Status | Verified by | Device check |
|---|---|---|---|---|---|
| NFR-01 | The app uses no permission of the system; what libraries add while the app is built is measured on the APK. | must | done | `scripts/check-privacy.sh`, `scripts/check-apk.sh` | — |
| NFR-02 | The app opens no connection and uses no network API. | must | done | `scripts/check-privacy.sh` | — |
| NFR-03 | The app contains no telemetry, no analytics and no crash reporting. | must | done | `scripts/check-privacy.sh`, `THIRD_PARTY.md` | — |
| NFR-04 | The app runs on Android 8.0 (API 26) and newer. | must | implemented | `app/build.gradle.kts` | not measured |
| NFR-05 | No source file is longer than 400 lines; above 550 lines it must be split. | must | done | `scripts/check-file-size.sh` | — |
| NFR-06 | Every class has a KDoc header. | must | done | `scripts/check-kdoc-headers.py` | — |
| NFR-07 | The unit tests run with zero skipped tests. | must | done | `scripts/check-test-reports.py` | — |
| NFR-08 | The dataset is validated before it is shown; a broken dataset shows an error. | must | done | `RecipeDatasetParserTest`, `ShippedDatasetTest` | — |
| NFR-09 | No secret and no local configuration is part of the repository. | must | done | `scripts/check-secrets.sh` | — |
| NFR-10 | Every dependency the build declares is declared once and documented with its licence; the components that arrive through another library are documented as well. | must | done | `scripts/check-dependencies.sh`, `THIRD_PARTY.md` | — |
| NFR-11 | Every control without a visible text has a content description. | should | implemented | Android Lint | not measured |
| NFR-12 | Android Lint runs without a warning. | must | done | `./gradlew :app:lintDebug` | — |

## Out of scope

| What | Why |
|---|---|
| Adding, editing or importing recipes | The dataset is a snapshot of Discophery; the app is a reader. |
| Synchronising with the web app or with a server | The app is offline by design (NFR-02). |
| Accounts, logins, ratings, comments | No personal data is collected (PRIVACY.md). |
| Home-screen widgets, wear, TV | Not part of the recipe part of Discophery. |
| A store release | The app is built from source; a store listing is a later step. |
| A clickable link in the PDF footer | Android's `PdfDocument` cannot add a link annotation. |

## Differences to the web app

The app follows the web app wherever a rule can be followed. These are the
places where it does not, and why.

| Difference | Why |
|---|---|
| The share text says "1 Portion" instead of "1 Portionen". | German grammar; the web app prints the plural form for one portion. |
| The quantities inside the steps of the PDF come from the same annotator as the screen. | One rule for the screen and the PDF; the web app uses a slightly different rule in its PDF. |
| The share menu has no entry for WhatsApp. | The share sheet of Android already lists every app that can take the text. |
| The address in the PDF footer is text, not a link. | See "Out of scope". |
| The search starts 250 ms after the last keystroke. | Every keystroke would otherwise write to the store and filter 843 recipes. |
| The interface is English or German; collection and tag names stay German. | The names are data, not interface text; a search for "Europa" has to match in every language. |
| The whole card of the recipe of the day opens the recipe; the web app has a button "Rezept öffnen". | The card is one touch target on a phone; the label of the button would repeat what the card already says. |
| A change that cannot be written to the device shows a message. | The web app writes into the browser storage and has no way to say that a write failed. |
