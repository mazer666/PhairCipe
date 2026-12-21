package com.phaircipe.core.domain

/**
 * The display names of the special categories (tags) of the dataset.
 *
 * The tags are part of the dataset, so their order and their German names live
 * next to the data and not in the string resources of the interface.
 *
 * Usage: `RecipeVocabulary.tagLabel(tag)` for a chip, `RecipeVocabulary.TAG_ORDER`
 * for the order of the filter bar.
 */
object RecipeVocabulary {
    /** The tags in the order in which the filter bar shows them. */
    val TAG_ORDER: List<String> = listOf(
        "vegetarisch", "vegan", "suppe", "curry", "ein-topf", "beilage", "zubehör",
        "dessert", "frühstück", "snack", "sauce", "dip", "backen", "blechgericht", "grill",
        "airfryer", "slow-cooker", "mikrowelle", "pfanne", "low-carb", "protein",
        "gemüse", "huhn", "vorrat", "fermentiert", "schnell", "sandwich", "glas",
        "smoothie", "rock-cook", "chinesisch",
    )

    private val TAG_LABELS: Map<String, String> = mapOf(
        "vegetarisch" to "Vegetarisch",
        "vegan" to "Vegan",
        "suppe" to "Suppe",
        "curry" to "Curry",
        "ein-topf" to "Ein Topf",
        "beilage" to "Beilage",
        "zubehör" to "Zubehör",
        "dessert" to "Dessert",
        "frühstück" to "Frühstück",
        "snack" to "Snack",
        "sauce" to "Sauce",
        "dip" to "Dip",
        "backen" to "Backen",
        "blechgericht" to "Blechgericht",
        "grill" to "Grill",
        "airfryer" to "Airfryer",
        "slow-cooker" to "Slow Cooker",
        "mikrowelle" to "Mikrowelle",
        "pfanne" to "Pfanne",
        "low-carb" to "Low Carb",
        "protein" to "Protein",
        "gemüse" to "Gemüse",
        "huhn" to "Huhn",
        "vorrat" to "Vorrat",
        "fermentiert" to "Fermentiert",
        "schnell" to "Schnell",
        "sandwich" to "Sandwich",
        "glas" to "Im Glas",
        "smoothie" to "Smoothie",
        "rock-cook" to "Rock & Cook",
        "chinesisch" to "Chinesisch",
    )

    /**
     * The display name of a tag.
     *
     * A tag that the dataset introduces later falls back to its own key, so
     * that a new tag is visible instead of being dropped.
     */
    fun tagLabel(tag: String): String = TAG_LABELS[tag] ?: tag
}
