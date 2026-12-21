package com.phaircipe.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.phaircipe.core.model.Recipe
import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeSort
import com.phaircipe.core.model.TagMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.Duration
import java.time.LocalDateTime

/**
 * The view model of the app: it holds the [RecipesController] across a change
 * of the configuration and runs its suspending actions.
 *
 * The view model contains no logic of its own — every rule lives in the
 * controller or in the core module, where it is tested. Two things belong to
 * it because they need the lifecycle of a screen: a write to the device that
 * fails is reported through [storageFailed] instead of crashing the app, and
 * the date is looked at again at midnight, so that the recipe of the day
 * changes while the app stays open.
 *
 * Usage: `val viewModel: RecipesViewModel = viewModel(factory = RecipesViewModel.factory(controller))`.
 */
class RecipesViewModel(private val controller: RecipesController) : ViewModel() {
    /** The state of the screens. */
    val uiState: StateFlow<RecipesUiState> = controller.uiState(viewModelScope)

    private val storageFailedState = MutableStateFlow(false)

    /**
     * True when the state could not be written to the device. The screen shows
     * a message and clears the flag with [acknowledgeStorageFailure].
     */
    val storageFailed: StateFlow<Boolean> = storageFailedState.asStateFlow()

    init {
        viewModelScope.launch { guard { controller.load() } }
        viewModelScope.launch {
            while (true) {
                delay(millisUntilNextMidnight())
                guard { controller.refreshDay() }
            }
        }
    }

    /** Opens a recipe. */
    fun openRecipe(recipeId: String) = controller.openRecipe(recipeId)

    /** Goes back to the previous recipe, or to the list. */
    fun goBack(): Boolean = controller.goBack()

    /** Closes the recipe and returns to the list. */
    fun closeRecipe() = controller.closeRecipe()

    /** Reads the dataset again after a failure. */
    fun retry() = launch { controller.reload() }

    /** Draws another recipe for today. */
    fun rerollDaily() = launch { controller.rerollDaily() }

    /** Sets the search query. */
    fun setQuery(query: String) = launch { controller.setQuery(query) }

    /** Selects a collection. */
    fun selectCollection(collection: RecipeCollection?) = launch { controller.selectCollection(collection) }

    /** Selects a region. */
    fun selectRegion(region: String?) = launch { controller.selectRegion(region) }

    /** Selects a category. */
    fun selectCategory(category: String?) = launch { controller.selectCategory(category) }

    /** Sets the sort order. */
    fun setSort(sort: RecipeSort) = launch { controller.setSort(sort) }

    /** Selects a tag, or deselects it. */
    fun toggleTag(tag: String) = launch { controller.toggleTag(tag) }

    /** Sets how the selected tags work together. */
    fun setTagMode(mode: TagMode) = launch { controller.setTagMode(mode) }

    /** Removes every restriction from the list. */
    fun resetFilter() = launch { controller.resetFilter() }

    /** Sets the number of servings of a recipe; a value below one resets it. */
    fun changeServings(recipe: Recipe, servings: Int) = launch { controller.changeServings(recipe, servings) }

    /** Checks or unchecks one step of a recipe. */
    fun toggleStep(recipe: Recipe, index: Int) = launch { controller.toggleStep(recipe, index) }

    /** Checks every step of a recipe, or unchecks every step. */
    fun setAllSteps(recipe: Recipe, checked: Boolean) = launch { controller.setAllSteps(recipe, checked) }

    /** Checks or unchecks one ingredient of a recipe. */
    fun toggleIngredient(recipe: Recipe, index: Int) = launch { controller.toggleIngredient(recipe, index) }

    /** Checks every ingredient of a recipe, or unchecks every ingredient. */
    fun setAllIngredients(recipe: Recipe, checked: Boolean) = launch { controller.setAllIngredients(recipe, checked) }

    /** Shows or hides the side dishes of every recipe. */
    fun setSidesEnabled(enabled: Boolean) = launch { controller.setSidesEnabled(enabled) }

    /** Clears the flag of a failed write after the screen has shown the message. */
    fun acknowledgeStorageFailure() {
        storageFailedState.value = false
    }

    private fun launch(action: suspend () -> Unit) {
        viewModelScope.launch { guard(action) }
    }

    /**
     * Runs [action]; a write that fails because the device cannot store the
     * state becomes a flag for the screen instead of an exception that ends
     * the coroutine and, with it, the app.
     */
    private suspend fun guard(action: suspend () -> Unit) {
        try {
            action()
        } catch (error: IOException) {
            storageFailedState.value = true
        }
    }

    /** Creates the view model with the controller it owns. */
    companion object {
        /** The factory that builds the view model with its controller. */
        fun factory(controller: RecipesController): ViewModelProvider.Factory = viewModelFactory {
            initializer { RecipesViewModel(controller) }
        }
    }
}

/** The milliseconds from now until the next local midnight; at least one second. */
private fun millisUntilNextMidnight(): Long {
    val now = LocalDateTime.now()
    val next = now.toLocalDate().plusDays(1).atStartOfDay()
    return Duration.between(now, next).toMillis().coerceAtLeast(1_000L)
}
