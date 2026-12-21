package com.phaircipe.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The collection a recipe is filed under.
 *
 * The [id] is the value used in `recipes.json`; the [label] is the German
 * display name. The labels are part of the language of the dataset, not of the
 * user interface — the recipes are German, and a search for "Europa" has to
 * match even when the interface language is English.
 *
 * Usage: `recipe.collection.label` in a filter chip, `RecipeCollection.ORDER`
 * for the order of the collection selector.
 */
@Serializable
enum class RecipeCollection(val id: String, val label: String) {
    @SerialName("einzelrezepte")
    EINZELREZEPTE("einzelrezepte", "Einzelrezepte"),

    @SerialName("europa")
    EUROPA("europa", "Europa"),

    @SerialName("asien")
    ASIEN("asien", "Asien"),

    @SerialName("afrika")
    AFRIKA("afrika", "Afrika"),

    @SerialName("naher-osten")
    NAHER_OSTEN("naher-osten", "Naher Osten"),

    @SerialName("lateinamerika")
    LATEINAMERIKA("lateinamerika", "Lateinamerika"),

    @SerialName("nordamerika")
    NORDAMERIKA("nordamerika", "Nordamerika"),

    @SerialName("australien")
    AUSTRALIEN("australien", "Australien"),

    @SerialName("klassiker")
    KLASSIKER("klassiker", "Klassiker"),

    @SerialName("us-klassiker")
    US_KLASSIKER("us-klassiker", "US-Klassiker"),
    ;

    /** The order of the collections in the filter bar. */
    companion object {
        /** The collections in the order in which the list shows them. */
        val ORDER: List<RecipeCollection> = entries.toList()
    }
}

/**
 * Where the photo of a recipe comes from.
 *
 * The shipped dataset contains AI-generated photos only; the value is kept
 * because it is part of the dataset format and because the detail view labels
 * an AI photo as such.
 *
 * Usage: `if (recipe.imageSource == ImageSource.AI) showBadge()`.
 */
@Serializable
enum class ImageSource {
    @SerialName("pdf")
    PDF,

    @SerialName("ai")
    AI,
}

/**
 * Where the recipe itself comes from: the PDF collection or an own composition.
 *
 * Usage: `recipe.origin == Origin.OWN` in the provenance line.
 */
@Serializable
enum class Origin {
    @SerialName("pdf")
    PDF,

    @SerialName("eigen")
    OWN,
}

/**
 * One ingredient of a recipe.
 *
 * [amount] is null when the recipe names no quantity; [estimated] is true when
 * the quantity was reconstructed. [group] names a section such as
 * "Sauce Bolognese".
 *
 * Usage: `AmountFormatter.ingredientText(ingredient, factor)`.
 */
@Serializable
data class Ingredient(
    val amount: Double? = null,
    val unit: String = "",
    val item: String,
    val note: String? = null,
    val group: String? = null,
    val estimated: Boolean = false,
)

/**
 * One preparation step. [group] is the optional section the step belongs to.
 *
 * Usage: `recipe.steps.forEachIndexed { index, step -> ... }`.
 */
@Serializable
data class RecipeStep(
    val text: String,
    val group: String? = null,
)

/**
 * An additional fact such as the cooking time or the oven temperature.
 *
 * Usage: `recipe.details.forEach { detail -> show(detail.label, detail.value) }`.
 */
@Serializable
data class RecipeDetail(
    val label: String,
    val value: String,
)

/**
 * A typical side dish, sauce or dip. [label] is the heading ("Dazu passt").
 *
 * Usage: `Sides.sideItems(recipe)` for the flat list of entries.
 */
@Serializable
data class RecipeSide(
    val label: String,
    val items: List<String> = emptyList(),
)

/**
 * A recipe as it is stored in `recipes.json`.
 *
 * The field names are the field names of the dataset. Fields that the dataset
 * may leave out have a default, so that a recipe without `sides` still parses.
 * [sourceLabel] is null when the recipe deliberately names no source.
 *
 * Usage: `val recipe = dataset.recipes.first()`.
 */
@Serializable
data class Recipe(
    val id: String,
    val title: String,
    val collection: RecipeCollection,
    val region: String,
    val category: String? = null,
    val servings: Int,
    val servingsEstimated: Boolean = false,
    val servingsNote: String? = null,
    val image: String,
    val imageSource: ImageSource,
    val description: String? = null,
    val tip: String? = null,
    val details: List<RecipeDetail> = emptyList(),
    val tags: List<String> = emptyList(),
    val dataNotes: List<String> = emptyList(),
    val origin: Origin,
    val sourceLabel: String? = null,
    val sourcePages: List<Int> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val steps: List<RecipeStep> = emptyList(),
    val sides: List<RecipeSide> = emptyList(),
)

/**
 * The answer of `recipes.json`: the metadata of the export and the recipes.
 *
 * Usage: `val data = RecipeDatasetParser.parse(text); data.recipes`.
 */
@Serializable
data class RecipeData(
    val version: Int,
    val generated: String,
    val source: String,
    val counts: Map<String, Int> = emptyMap(),
    val recipes: List<Recipe>,
)
