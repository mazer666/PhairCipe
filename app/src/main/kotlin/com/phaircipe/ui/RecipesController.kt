package com.phaircipe.ui

import com.phaircipe.core.data.DatasetException
import com.phaircipe.core.domain.DailyRecipePicker
import com.phaircipe.core.domain.ProgressTracker
import com.phaircipe.core.domain.RecipeSearchIndex
import com.phaircipe.core.model.Recipe
import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeFilter
import com.phaircipe.core.model.RecipeSort
import com.phaircipe.core.model.TagMode
import com.phaircipe.data.AppStateStore
import com.phaircipe.data.RecipeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.io.IOException
import java.time.LocalDate
import kotlin.random.Random

/**
 * The logic behind the screens: what is open, what the filter is, and what
 * the user has checked.
 *
 * The controller owns no Android type. It reads the dataset once, keeps the
 * navigation in memory and writes everything else through the store, so the
 * whole behaviour can be tested on the JVM.
 *
 * Usage: `val state = controller.uiState(scope); controller.openRecipe(id)`.
 */
class RecipesController(
    private val repository: RecipeRepository,
    private val store: AppStateStore,
    private val random: Random = Random.Default,
    private val today: () -> LocalDate = { LocalDate.now() },
) {
    private val loadState = MutableStateFlow<RecipesLoadState>(RecipesLoadState.Loading)
    private val navigation = MutableStateFlow(NavigationState())

    /**
     * The date the recipe of the day is computed for. It is a state of its
     * own, so that a new day is picked up while the app stays open.
     */
    private val day = MutableStateFlow(today())

    /**
     * The state of the screens, derived from the dataset, the stored state,
     * the stored filter and the navigation. The flow is shared in [scope] and
     * stays active while a screen collects it.
     */
    fun uiState(scope: CoroutineScope): StateFlow<RecipesUiState> =
        combine(loadState, store.cooking, store.filter, navigation, day) { load, cooking, filter, nav, today ->
            RecipesUiState.of(load, cooking, filter, nav, today)
        }.stateIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), RecipesUiState())

    /** Reads the dataset, unless it is already loaded. */
    suspend fun load() {
        if (loadState.value !is RecipesLoadState.Loading) return
        readDataset()
    }

    /** Reads the dataset again after a failure. */
    suspend fun reload() {
        loadState.value = RecipesLoadState.Loading
        readDataset()
    }

    /** Opens a recipe; the recipe that was open becomes the way back. */
    fun openRecipe(recipeId: String) {
        navigation.update { current ->
            if (current.openId == recipeId) {
                current
            } else {
                val history = current.openId?.let { current.history + it } ?: current.history
                NavigationState(openId = recipeId, history = history.takeLast(MAX_HISTORY))
            }
        }
    }

    /**
     * Goes back to the recipe the user came from, or to the list when there
     * is none. Returns true when a recipe is still open afterwards.
     */
    fun goBack(): Boolean {
        navigation.update { current ->
            val previous = current.history.lastOrNull()
            if (previous == null) NavigationState() else NavigationState(previous, current.history.dropLast(1))
        }
        return navigation.value.openId != null
    }

    /** Closes the recipe and returns to the list. */
    fun closeRecipe() {
        navigation.value = NavigationState()
    }

    /** Draws another recipe for today. */
    suspend fun rerollDaily() {
        val loaded = loadState.value as? RecipesLoadState.Loaded ?: return
        val cooking = store.cooking.first()
        val current = DailyRecipePicker.resolve(loaded.data.recipes, cooking.daily, day.value)?.recipe
        val pick = DailyRecipePicker.reroll(loaded.data.recipes, current, day.value, random) ?: return
        store.updateCooking { it.withDaily(pick.state) }
    }

    /** Sets the search query. */
    suspend fun setQuery(query: String) = updateFilter { it.copy(query = query) }

    /** Selects a collection; region and category start over. */
    suspend fun selectCollection(collection: RecipeCollection?) =
        updateFilter { it.copy(collection = collection, region = null, category = null) }

    /** Selects a region; the category starts over. */
    suspend fun selectRegion(region: String?) = updateFilter { it.copy(region = region, category = null) }

    /** Selects a category. */
    suspend fun selectCategory(category: String?) = updateFilter { it.copy(category = category) }

    /** Sets the sort order. */
    suspend fun setSort(sort: RecipeSort) = updateFilter { it.copy(sort = sort) }

    /** Selects a tag, or deselects it when it is selected. */
    suspend fun toggleTag(tag: String) = updateFilter { current ->
        val tags = if (tag in current.tags) current.tags - tag else current.tags + tag
        current.copy(tags = tags)
    }

    /** Sets how the selected tags work together. */
    suspend fun setTagMode(mode: TagMode) = updateFilter { it.copy(tagMode = mode) }

    /**
     * Removes every restriction from the list. The sort order and the tag mode
     * stay, exactly as in the web app: they are not restrictions, but the way
     * the list is shown.
     */
    suspend fun resetFilter() = updateFilter { current -> RecipeFilter(sort = current.sort, tagMode = current.tagMode) }

    /** Sets the number of servings of a recipe; a value below one resets it. */
    suspend fun changeServings(recipe: Recipe, servings: Int) =
        store.updateCooking { it.withServings(recipe.id, servings) }

    /** Checks or unchecks one step of a recipe. */
    suspend fun toggleStep(recipe: Recipe, index: Int) =
        store.updateCooking { it.withToggledStep(recipe, index) }

    /** Checks every step of a recipe, or unchecks every step. */
    suspend fun setAllSteps(recipe: Recipe, checked: Boolean) =
        store.updateCooking { it.withSteps(recipe, if (checked) ProgressTracker.all(recipe.steps.size) else emptySet()) }

    /** Checks or unchecks one ingredient of a recipe. */
    suspend fun toggleIngredient(recipe: Recipe, index: Int) =
        store.updateCooking { it.withToggledIngredient(recipe, index) }

    /** Checks every ingredient of a recipe, or unchecks every ingredient. */
    suspend fun setAllIngredients(recipe: Recipe, checked: Boolean) =
        store.updateCooking { it.withIngredients(recipe, if (checked) ProgressTracker.all(recipe.ingredients.size) else emptySet()) }

    /** Shows or hides the side dishes of every recipe. */
    suspend fun setSidesEnabled(enabled: Boolean) =
        store.updateCooking { it.withSidesEnabled(enabled) }

    private suspend fun readDataset() {
        val loaded = try {
            val data = repository.load()
            RecipesLoadState.Loaded(data, RecipeSearchIndex(data.recipes), data.recipes.associateBy { it.id })
        } catch (error: DatasetException) {
            RecipesLoadState.Failed(error.message ?: "The recipe data is not valid.")
        } catch (error: IOException) {
            RecipesLoadState.Failed("The recipe data could not be read (${error.message}).")
        }
        loadState.value = loaded
        if (loaded is RecipesLoadState.Loaded) rememberDailyRecipe(loaded)
    }

    /**
     * Stores the recipe of the day, so that a later change of the dataset
     * cannot move today's suggestion.
     */
    private suspend fun rememberDailyRecipe(loaded: RecipesLoadState.Loaded) {
        val cooking = store.cooking.first()
        val pick = DailyRecipePicker.resolve(loaded.data.recipes, cooking.daily, day.value) ?: return
        if (pick.state != cooking.daily) store.updateCooking { it.withDaily(pick.state) }
    }

    /**
     * Looks at the date again, so that the recipe of the day changes when the
     * app stays open across midnight.
     */
    suspend fun refreshDay() {
        val now = today()
        if (now == day.value) return
        day.value = now
        val loaded = loadState.value as? RecipesLoadState.Loaded ?: return
        rememberDailyRecipe(loaded)
    }

    private suspend fun updateFilter(transform: (RecipeFilter) -> RecipeFilter) {
        store.updateFilter(transform)
    }

    /** The limits of the controller. */
    private companion object {
        /** How long the state stays active after the last screen stopped collecting it. */
        const val STOP_TIMEOUT_MILLIS = 5_000L

        /** How many steps back the navigation remembers. */
        const val MAX_HISTORY = 50
    }
}
