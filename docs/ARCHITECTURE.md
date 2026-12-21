# Architecture

## The idea

The rules of the product live in one module that knows nothing about Android,
and the app shows what that module computes. A screen never filters, sorts,
scales or formats on its own.

```
┌──────────────────────────────────────────────────────────────────────┐
│ :app  (Android)                                                      │
│                                                                      │
│  MainActivity ──► PhairCipeApp ──► HomeScreen / RecipeDetailScreen   │
│                        │                (Compose, no logic)          │
│                        ▼                                             │
│                 RecipesViewModel ──► RecipesController               │
│                                          │            │              │
│                     RecipeRepository ◄───┘            └──► AppStateStore
│                     (assets)                          (DataStore)    │
│                                                                      │
│  RecipePdfWriter · RecipeExport · RecipeShare · RecipePhotos         │
└───────────────────────────────┬──────────────────────────────────────┘
                                │
┌───────────────────────────────▼──────────────────────────────────────┐
│ :core  (plain Kotlin, no Android)                                    │
│                                                                      │
│  model      Recipe, Ingredient, RecipeFilter, …                      │
│  domain     AmountFormatter, TextNormalizer, RecipeSearchIndex,      │
│             RecipeQuery, ProgressTracker, DailyRecipePicker,         │
│             IngredientHighlighter, StepAnnotator, Sides, ShareText   │
│  data       RecipeDatasetParser (reads and validates recipes.json)   │
│  state      CookingState, CookingStateCodec                          │
└──────────────────────────────────────────────────────────────────────┘
```

## The modules

### `:core`

Everything that decides something:

- **model** — the shape of the dataset and of the filter. The field names are
  the field names of `recipes.json`.
- **domain** — the rules: how a quantity is scaled and formatted, how text is
  normalised for the search, which recipes pass a filter, how they are sorted,
  how the recipe of the day is chosen, which words in a step are ingredients,
  which sides link to which recipe, and how the share text is built.
- **data** — the parser. It reads the JSON and checks the rules the app relies
  on (unique slug ids, a plain photo name, a title, at least one ingredient and
  one step, finite quantities).
- **state** — everything the user did, as one immutable value, and its JSON
  form.

The module has no Android dependency, so its tests run on the JVM in
seconds.

### `:app`

Everything that shows or hands something over:

- **data** — `AssetRecipeRepository` reads the dataset from the assets once,
  `DataStoreAppStateStore` keeps the state on the device, `RecipePhotos`
  decodes a photo, `RecipeExport` writes the PDF and the shared photo,
  `RecipeLinks` builds the address of a recipe in the web app.
- **ui** — `RecipesController` (what the app does), `RecipesViewModel` (keeps
  the controller across a rotation), `RecipesUiState` (what a screen shows),
  the screens and the small components.
- **pdf** — the PDF writer.
- **share** — the intents.

## The state is derived, never stored twice

`RecipesUiState.of(...)` computes everything a screen shows from four inputs:
the dataset, the stored cooking state, the stored filter and the navigation.

```
dataset + cooking state + filter + navigation  ──►  RecipesUiState
                                                     ├─ visible      (filtered, sorted)
                                                     ├─ tagCounts    (for the filter bar)
                                                     ├─ regions, categories
                                                     ├─ daily        (recipe of the day)
                                                     ├─ openRecipe, previousRecipeTitle
                                                     ├─ accessoryRecipes, usedIn
                                                     └─ cooking      (servings, checked items)
```

The visible list is not stored anywhere. A screen can therefore never show a
list that disagrees with the filter, and a filter that no longer fits the data
is dropped in `of()`: a region the selected collection does not have, a
category the selection does not have, and a tag that is not in the vocabulary.
The list is therefore never empty because of a filter the user cannot see.

## The navigation is the state

There is no navigation library. `NavigationState` holds the open recipe and
the ids the user came from; `openRecipe` is still open → nothing happens;
`goBack()` returns to the previous recipe or to the list. The system back
button calls `goBack()`. See [ADR-0003](adr/ADR-0003-no-navigation-library.md).

## Loading, failure, and the recipe of the day

The controller reads the dataset once. A dataset that cannot be read or does
not pass the parser ends in `RecipesLoadState.Failed` with the message of the
parser; the screen shows it and offers "Try again".

After a successful read, the recipe of the day is stored, so that a later
change of the dataset cannot move today's suggestion.

## The PDF

`RecipePdfWriter` writes an A4 PDF with `android.graphics.pdf.PdfDocument`
(no library, see [ADR-0006](adr/ADR-0006-pdf-without-a-library.md)). The
document is rendered twice: once to learn the number of pages, once to write
it, because Android allows only one open page and the footer needs the total.
The quantities in the steps come from the same annotator as the screen.

## Sharing

`RecipeExport` writes the PDF or the photo into `cache/share/`;
`RecipeShare` builds the intent and hands the file over through a
`FileProvider` that is not exported. The directory is emptied when the app
starts. "Save as PDF" writes into the document the user picked and keeps no
copy.

## What the app does not use

- No dependency injection framework — see
  [ADR-0002](adr/ADR-0002-manual-dependency-injection.md).
- No navigation library — see
  [ADR-0003](adr/ADR-0003-no-navigation-library.md).
- No networking library, no analytics, no crash reporting.
- No database: the dataset is read-only and shipped in the assets; the state
  is a few hundred bytes in a `DataStore` file.
