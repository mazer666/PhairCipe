package com.phaircipe.core.domain

import com.phaircipe.core.model.Recipe

/**
 * How much of a recipe is done: the number of checked items and the total.
 *
 * Usage: `ProgressTracker.stepProgress(recipe, state.stepsOf(recipe.id))`.
 */
data class Progress(val done: Int, val total: Int)

/**
 * The pure operations behind the checkable ingredients and steps.
 *
 * The checked indices are stored per recipe in the [com.phaircipe.core.state.CookingState];
 * this object only computes with them, so that the rules can be tested
 * without a store.
 *
 * Usage: `ProgressTracker.toggle(current, index, total)`.
 */
object ProgressTracker {
    /** The number of checked steps; an index outside the recipe does not count. */
    fun stepProgress(recipe: Recipe, checked: Set<Int>): Progress =
        Progress(checked.count { it in recipe.steps.indices }, recipe.steps.size)

    /** The number of checked ingredients; an index outside the recipe does not count. */
    fun ingredientProgress(recipe: Recipe, checked: Set<Int>): Progress =
        Progress(checked.count { it in recipe.ingredients.indices }, recipe.ingredients.size)

    /**
     * The new set after toggling [index]. An index outside `0 until total` is
     * ignored: a stale index can never grow the set.
     */
    fun toggle(checked: Set<Int>, index: Int, total: Int): Set<Int> {
        if (index !in 0 until total) return checked
        return if (index in checked) checked - index else checked + index
    }

    /** Every index of a list of [total] items. */
    fun all(total: Int): Set<Int> = (0 until total).toSet()

    /**
     * The number of recipes that have at least one checked step — the recipes
     * the user is currently cooking.
     */
    fun countRecipesInProgress(
        recipes: List<Recipe>,
        checkedSteps: Map<String, Set<Int>>,
    ): Int = recipes.count { recipe ->
        val checked = checkedSteps[recipe.id] ?: return@count false
        checked.any { it in recipe.steps.indices }
    }
}
