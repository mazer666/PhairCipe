# Where to Change What

Read this before you edit anything. The paths are the real ones.

| I want to change … | That is here |
|---|---|
| How a quantity is scaled or formatted | `core/src/main/kotlin/com/phaircipe/core/domain/AmountFormatter.kt` |
| What the search matches | `core/…/domain/RecipeSearchIndex.kt` (the haystack), `core/…/domain/TextNormalizer.kt` (the normalisation) |
| Which recipes pass a filter, or the sort order | `core/…/domain/RecipeQuery.kt` |
| How the recipe of the day is chosen | `core/…/domain/DailyRecipePicker.kt` |
| Which words in a step are ingredients, and where the quantity is shown | `core/…/domain/IngredientHighlighter.kt`, `core/…/domain/StepAnnotator.kt` |
| How sides link to their own recipe | `core/…/domain/Sides.kt` |
| The text that is shared | `core/…/domain/ShareText.kt` |
| The display names of the tags | `core/…/domain/RecipeVocabulary.kt` |
| A field of the dataset, or a rule the dataset must follow | `core/…/model/Recipe.kt`, `core/…/data/RecipeDatasetParser.kt` |
| What the user did (state) and how it is stored | `core/…/state/CookingState.kt`, `core/…/state/CookingStateCodec.kt` |
| What the app does when the user acts | `app/src/main/kotlin/com/phaircipe/ui/RecipesController.kt` |
| What a screen shows | `app/…/ui/RecipesUiState.kt` |
| The home screen | `app/…/ui/home/HomeScreen.kt` and the files next to it |
| The detail screen | `app/…/ui/detail/RecipeDetailScreen.kt` and the files next to it |
| A text of the interface | `app/src/main/res/values/strings.xml` **and** `values-de/strings.xml` |
| A word of the shared text or of the PDF | the same two files; the words are handed to `ShareLabels` and `PdfLabels` |
| The colours of the interface | `app/…/ui/theme/Theme.kt` |
| The layout of the PDF | `app/…/pdf/RecipePdfWriter.kt`, `app/…/pdf/PdfLayout.kt` |
| What is shared, and how | `app/…/share/RecipeShare.kt`, `app/…/data/RecipeExport.kt` |
| How a photo is read | `app/…/data/RecipePhotos.kt`, `app/…/ui/common/RecipeImage.kt` |
| The address that is shared and printed | `app/…/data/RecipeLinks.kt` |
| A library version | `gradle/libs.versions.toml` **and** `THIRD_PARTY.md` |
| A gate | `scripts/` **and** `docs/quality/QUALITY.md` |
| What the built APK may contain | `scripts/allowlists/` **and** `docs/security/PERMISSIONS.md` |
| The recipes or the photos | `scripts/sync-dataset.sh`, then `docs/DATASET.md` |
| A requirement | `docs/spec/REQUIREMENTS.md` **and** `docs/spec/ACCEPTANCE_CRITERIA.md` |
| A decision that was accepted | a new ADR in `docs/adr/` |

`core/…` is `core/src/main/kotlin/com/phaircipe/core`, `app/…` is
`app/src/main/kotlin/com/phaircipe`.

## Two rules that are easy to break

1. **A rule belongs in `core`, not in a screen.** If a screen computes
   something, the rule is in the wrong place: it cannot be tested on the JVM,
   and the PDF or the share text will do it differently.
2. **The visible list is never stored.** It is derived in
   `RecipesUiState.of()`. A second copy of it somewhere is the beginning of
   a list that disagrees with the filter.
