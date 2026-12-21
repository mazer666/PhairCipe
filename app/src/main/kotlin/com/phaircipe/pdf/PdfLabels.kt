package com.phaircipe.pdf

/**
 * The words of the PDF that do not belong to the recipe.
 *
 * WHY: the layout of the PDF is the same in every language, but its headings,
 * its note about the photo, the number of portions and the page number are
 * words — they come from the string resources of the app, so that a PDF in an
 * English interface is English while the recipe itself stays German.
 *
 * Usage: `RecipePdfWriter(photos).write(recipe, servings, url, true, labels, output)`.
 */
data class PdfLabels(
    /** The heading of the tip box. */
    val tip: String,
    /** The caption under the photo. */
    val photoNote: String,
    /** The heading above the ingredients. */
    val ingredients: String,
    /** The heading above the steps. */
    val steps: String,
    /** The heading above the sides and sauces. */
    val sides: String,
    /** "1 portion" or "4 portions" for the given number of servings. */
    val portions: (Int) -> String,
    /** The page number in the footer, with `%1$d` and `%2$d` for the page and the total. */
    val page: String,
)
