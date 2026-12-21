package com.phaircipe.core.domain

import com.phaircipe.core.model.Recipe

/**
 * Builds the text that is shared or copied for a recipe.
 *
 * The text is the recipe itself — title, the short description, the scaled
 * ingredients, the numbered steps, the sides, the tip, the note that the photo
 * is AI-generated, and the link to the recipe — in the words of [ShareLabels].
 * The recipe stays German in every language; the headings follow the interface.
 *
 * Usage: `ShareText.build(recipe, servings, url, includeSides = true, labels)`.
 */
object ShareText {
    /** The text of [recipe] for [servings] portions, in the words of [labels]. */
    fun build(
        recipe: Recipe,
        servings: Int,
        url: String,
        includeSides: Boolean,
        labels: ShareLabels,
    ): String {
        val factor = AmountFormatter.servingsFactor(recipe, servings)
        val lines = mutableListOf<String>()

        lines.add(recipe.title)
        val meta = listOfNotNull(
            recipe.region.takeIf { it.isNotEmpty() },
            recipe.category?.takeIf { it.isNotEmpty() },
            labels.portions(servings),
        )
        if (meta.isNotEmpty()) lines.add(meta.joinToString(" · "))
        if (!recipe.description.isNullOrEmpty()) {
            lines.add("")
            lines.add(recipe.description)
        }

        lines.add("")
        lines.add(labels.ingredients)
        for (ingredient in recipe.ingredients) {
            lines.add("• " + AmountFormatter.ingredientText(ingredient, factor))
        }

        lines.add("")
        lines.add(labels.steps)
        recipe.steps.forEachIndexed { index, step ->
            lines.add("${index + 1}. ${step.text}")
        }

        if (includeSides) {
            val sides = Sides.sideItems(recipe)
            if (sides.isNotEmpty()) {
                lines.add("")
                lines.add(labels.sides)
                for (side in sides) lines.add("• $side")
            }
        }

        if (!recipe.tip.isNullOrEmpty()) {
            lines.add("")
            lines.add("${labels.tip} ${recipe.tip}")
        }

        lines.add("")
        lines.add(labels.photoNote)
        lines.add("${labels.link} $url")
        return lines.joinToString("\n")
    }
}
