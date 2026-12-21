package com.phaircipe.ui

import com.phaircipe.core.domain.DailyRecipePicker
import com.phaircipe.core.domain.RecipeQuery
import com.phaircipe.core.domain.RecipeSearchIndex
import com.phaircipe.core.domain.RecipeVocabulary
import com.phaircipe.core.domain.Sides
import com.phaircipe.core.model.Recipe
import com.phaircipe.core.model.RecipeData
import com.phaircipe.core.model.RecipeFilter
import com.phaircipe.core.state.CookingState
import java.time.LocalDate

/**
 * What the app knows about the dataset.
 *
 * Usage: `when (val load = state.load) { is RecipesLoadState.Loaded -> ... }`.
 */
sealed interface RecipesLoadState {
    /** The dataset is being read. */
    data object Loading : RecipesLoadState

    /**
     * The dataset is in memory, with the search index and the recipes by id.
     * The index and the map are built once, when the dataset is read.
     */
    data class Loaded(
        val data: RecipeData,
        val index: RecipeSearchIndex,
        val byId: Map<String, Recipe>,
    ) : RecipesLoadState

    /** The dataset could not be read; [message] says why. */
    data class Failed(val message: String) : RecipesLoadState
}

/**
 * Which recipe is open, and the recipes the user came from.
 *
 * [history] holds the ids the user opened before, the last one first, so that
 * "back" returns to the recipe the user was looking at before.
 *
 * Usage: `navigation.copy(openId = id, history = navigation.history + previous)`.
 */
data class NavigationState(
    val openId: String? = null,
    val history: List<String> = emptyList(),
)

/**
 * Everything a screen of the app shows.
 *
 * The state is derived: [of] computes it from the dataset, the stored state,
 * the stored filter and the navigation. Nothing in it is stored separately,
 * so a screen can never show a list that disagrees with the filter.
 *
 * Usage: `val state = RecipesUiState.of(load, cooking, filter, navigation, today)`.
 */
data class RecipesUiState(
    val loading: Boolean = true,
    val errorMessage: String? = null,
    val totalCount: Int = 0,
    val filter: RecipeFilter = RecipeFilter(),
    val visible: List<Recipe> = emptyList(),
    val tagCounts: Map<String, Int> = emptyMap(),
    val regions: List<String> = emptyList(),
    val categories: List<String> = emptyList(),
    val daily: Recipe? = null,
    val openRecipe: Recipe? = null,
    val previousRecipeTitle: String? = null,
    val accessoryRecipes: Map<String, Recipe> = emptyMap(),
    val recipesById: Map<String, Recipe> = emptyMap(),
    val usedIn: List<Recipe> = emptyList(),
    val cooking: CookingState = CookingState(),
) {
    /** Builds the state from its inputs; see [of]. */
    companion object {
        /**
         * The state for the given inputs.
         *
         * A stored region, category or tag that the current selection does not
         * offer is dropped, so that the list is never empty because of a filter
         * the user cannot see. The web app does the same when it renders its
         * filter: a region that the collection no longer has is reset, and a
         * stored tag that is not in the vocabulary is forgotten.
         */
        fun of(
            load: RecipesLoadState,
            cooking: CookingState,
            filter: RecipeFilter,
            navigation: NavigationState,
            today: LocalDate,
        ): RecipesUiState {
            val loaded = load as? RecipesLoadState.Loaded
                ?: return RecipesUiState(
                    loading = load is RecipesLoadState.Loading,
                    errorMessage = (load as? RecipesLoadState.Failed)?.message,
                    filter = filter,
                    cooking = cooking,
                )
            val recipes = loaded.data.recipes
            val regions = RecipeQuery.regionsFor(recipes, filter.collection)
            val region = filter.region?.takeIf { it in regions }
            val categories = RecipeQuery.categoriesFor(recipes, filter.collection, region)
            val effective = filter.copy(
                region = region,
                category = filter.category?.takeIf { it in categories },
                tags = filter.tags.filterTo(mutableSetOf()) { it in RecipeVocabulary.TAG_ORDER },
            )
            val visible = RecipeQuery.sortRecipes(
                RecipeQuery.filterRecipes(recipes, effective, loaded.index),
                effective.sort,
            )
            val open = navigation.openId?.let { loaded.byId[it] }
            return RecipesUiState(
                loading = false,
                totalCount = recipes.size,
                filter = effective,
                visible = visible,
                tagCounts = RecipeQuery.countTags(recipes, effective, loaded.index),
                regions = regions,
                categories = categories,
                daily = DailyRecipePicker.resolve(recipes, cooking.daily, today)?.recipe,
                openRecipe = open,
                previousRecipeTitle = navigation.history.lastOrNull()?.let { loaded.byId[it]?.title },
                accessoryRecipes = Sides.accessoryByTitle(recipes),
                recipesById = loaded.byId,
                usedIn = open?.let { recipe -> Sides.usedIn(recipe, recipes) }.orEmpty(),
                cooking = cooking,
            )
        }
    }
}
