package com.phaircipe.core.domain

import com.phaircipe.core.model.Recipe
import java.util.Locale

/**
 * A piece of a step text as it is shown: plain text, a highlighted ingredient,
 * or the scaled quantity that belongs to a highlighted ingredient.
 *
 * Usage: `segments.forEach { segment -> if (segment.highlighted) ... }`.
 */
data class StepSegment(
    val text: String,
    val highlighted: Boolean,
    val amount: String? = null,
)

/**
 * Prepares the step texts of a recipe for the detail view and for the PDF.
 *
 * The ingredients of a step are highlighted, and the first mention of an
 * ingredient carries its scaled quantity in brackets. When the exact name of
 * an ingredient stands in the step, only that mention carries the quantity.
 * The rule is applied once for the whole recipe, so that an ingredient is
 * annotated at most one time.
 *
 * Usage: `StepAnnotator.annotateSteps(recipe, servings)[stepIndex]`.
 */
object StepAnnotator {
    /**
     * The segments of every step of [recipe] for [servings] portions.
     * The result has one list per step, in the order of the steps.
     */
    fun annotateSteps(recipe: Recipe, servings: Int): List<List<StepSegment>> {
        val terms = IngredientHighlighter.ingredientTerms(recipe.ingredients)
        val termMap = IngredientHighlighter.ingredientTermMap(recipe.ingredients)
        val preferred = IngredientHighlighter.preferredTerms(recipe.ingredients)
        val factor = AmountFormatter.servingsFactor(recipe, servings)
        val annotated = mutableSetOf<Int>()

        return recipe.steps.map { step ->
            val lowerStep = step.text.lowercase(Locale.ROOT)
            val segments = mutableListOf<StepSegment>()
            for (segment in IngredientHighlighter.splitHighlights(step.text, terms)) {
                if (segment.text.isEmpty()) continue
                if (!segment.highlighted) {
                    segments.add(StepSegment(segment.text, highlighted = false))
                    continue
                }
                val mention = segment.text.lowercase(Locale.ROOT)
                val ingredientIndex = termMap[mention]
                var amount: String? = null
                if (ingredientIndex != null && ingredientIndex !in annotated) {
                    val exact = preferred[ingredientIndex]
                    val exactNameStandsInStep = exact.isNotEmpty() && lowerStep.contains(exact)
                    if (!exactNameStandsInStep || mention == exact) {
                        val value = AmountFormatter.amountColumn(
                            recipe.ingredients[ingredientIndex],
                            factor,
                        )
                        if (value.isNotEmpty()) {
                            annotated.add(ingredientIndex)
                            amount = value
                        }
                    }
                }
                segments.add(StepSegment(segment.text, highlighted = true, amount = amount))
            }
            segments
        }
    }
}
