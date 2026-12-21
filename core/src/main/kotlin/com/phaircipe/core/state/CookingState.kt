package com.phaircipe.core.state

import com.phaircipe.core.domain.AmountFormatter
import com.phaircipe.core.domain.ProgressTracker
import com.phaircipe.core.model.Recipe

/**
 * The recipe of the day that was chosen for a date.
 *
 * [date] is the date key (JJJJ-MM-TT); [recipeId] is the chosen recipe.
 *
 * Usage: `state.daily?.let { DailyRecipePicker.resolve(recipes, it, today) }`.
 */
data class DailyState(val date: String, val recipeId: String)

/**
 * Everything the user has done in the app, as one immutable value.
 *
 * The state holds the checked steps and ingredients, the chosen number of
 * servings, the recipe of the day and the side-dish switch. Every operation
 * returns a new state; nothing is stored inside the app's logic, so the state
 * can be tested and persisted as a whole.
 *
 * Usage: `val next = state.withToggledStep(recipe, index)`.
 */
data class CookingState(
    val checkedSteps: Map<String, Set<Int>> = emptyMap(),
    val checkedIngredients: Map<String, Set<Int>> = emptyMap(),
    val servings: Map<String, Int> = emptyMap(),
    val daily: DailyState? = null,
    val sidesEnabled: Boolean = true,
) {
    /** The checked step indices of a recipe. */
    fun stepsOf(recipeId: String): Set<Int> = checkedSteps[recipeId].orEmpty()

    /** The checked ingredient indices of a recipe. */
    fun ingredientsOf(recipeId: String): Set<Int> = checkedIngredients[recipeId].orEmpty()

    /**
     * The chosen number of servings of a recipe, or the recipe's own number.
     * A stored value outside the allowed range is ignored.
     */
    fun servingsFor(recipe: Recipe): Int {
        val stored = servings[recipe.id] ?: return recipe.servings
        return if (stored in 1..AmountFormatter.MAX_SERVINGS) stored else recipe.servings
    }

    /** The state after toggling one step of [recipe]. */
    fun withToggledStep(recipe: Recipe, index: Int): CookingState {
        val next = ProgressTracker.toggle(stepsOf(recipe.id), index, recipe.steps.size)
        return withSteps(recipe, next)
    }

    /**
     * The state with the given checked steps. Indices outside the recipe are
     * dropped; a recipe without a checked step has no entry at all.
     */
    fun withSteps(recipe: Recipe, indices: Set<Int>): CookingState {
        val valid = indices.filterTo(mutableSetOf()) { it in recipe.steps.indices }
        return copy(checkedSteps = checkedSteps.withEntry(recipe.id, valid))
    }

    /** The state after toggling one ingredient of [recipe]. */
    fun withToggledIngredient(recipe: Recipe, index: Int): CookingState {
        val next = ProgressTracker.toggle(ingredientsOf(recipe.id), index, recipe.ingredients.size)
        return withIngredients(recipe, next)
    }

    /** The state with the given checked ingredients; see [withSteps]. */
    fun withIngredients(recipe: Recipe, indices: Set<Int>): CookingState {
        val valid = indices.filterTo(mutableSetOf()) { it in recipe.ingredients.indices }
        return copy(checkedIngredients = checkedIngredients.withEntry(recipe.id, valid))
    }

    /**
     * The state with a chosen number of servings. A value below one removes
     * the choice, so that the recipe falls back to its own number; every other
     * value is rounded and limited to the range of the stepper.
     */
    fun withServings(recipeId: String, servings: Int): CookingState {
        val next = if (servings < 1) {
            this.servings - recipeId
        } else {
            this.servings + (recipeId to servings.coerceIn(1, AmountFormatter.MAX_SERVINGS))
        }
        return copy(servings = next)
    }

    /** The state with the recipe of the day. */
    fun withDaily(daily: DailyState?): CookingState = copy(daily = daily)

    /** The state with the side-dish switch in the given position. */
    fun withSidesEnabled(enabled: Boolean): CookingState = copy(sidesEnabled = enabled)

    private fun Map<String, Set<Int>>.withEntry(id: String, values: Set<Int>): Map<String, Set<Int>> =
        if (values.isEmpty()) this - id else this + (id to values)
}
