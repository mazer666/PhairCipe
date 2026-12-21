package com.phaircipe.data

import com.phaircipe.core.model.Recipe

/**
 * The web address of a recipe.
 *
 * PhairCipe itself is offline and has no address of its own. The shared text
 * and the PDF therefore link to the recipe in the Discophery web app, where
 * the same dataset is published. The link is the only thing in the app that
 * points at the network, and nothing is ever loaded from it.
 *
 * Usage: `RecipeLinks.webUrl(recipe)`.
 */
object RecipeLinks {
    private const val WEB_BASE = "https://mazer666.github.io/discophery/#rezept/"

    /**
     * The address of [recipe] in the web app.
     *
     * The id of a recipe is a slug (lower-case letters, digits and hyphens —
     * the dataset parser enforces it), so it can be appended as it is.
     */
    fun webUrl(recipe: Recipe): String = WEB_BASE + recipe.id
}
