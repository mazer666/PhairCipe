package com.phaircipe.core.domain

/**
 * The words of the shared text that do not belong to the recipe.
 *
 * WHY in core: the shape of the text is a rule of the product and is tested on
 * the JVM; the words come from the string resources of the app, so that the
 * shared text follows the language of the interface while the recipe itself
 * stays German in every language.
 *
 * Usage: `ShareText.build(recipe, servings, url, true, labels)`.
 */
data class ShareLabels(
    /** The heading above the ingredients, with its punctuation. */
    val ingredients: String,
    /** The heading above the steps. */
    val steps: String,
    /** The heading above the sides and sauces. */
    val sides: String,
    /** The word in front of the tip. */
    val tip: String,
    /** The note that the photo is AI-generated. */
    val photoNote: String,
    /** The word in front of the address of the recipe. */
    val link: String,
    /** "1 portion" or "4 portions" for the given number of servings. */
    val portions: (Int) -> String,
)
