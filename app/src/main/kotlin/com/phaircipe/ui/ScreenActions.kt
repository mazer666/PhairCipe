package com.phaircipe.ui

import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeSort
import com.phaircipe.core.model.TagMode

/**
 * Everything the home screen can ask for.
 *
 * The screen itself holds no logic: it shows the state and calls these
 * functions, so the same screen can be shown with real actions or, in a
 * preview, with actions that do nothing.
 *
 * Usage: `HomeScreen(state, actions = HomeActions(openRecipe = viewModel::openRecipe, ...))`.
 */
data class HomeActions(
    val openRecipe: (String) -> Unit,
    val reroll: () -> Unit,
    val query: (String) -> Unit,
    val collection: (RecipeCollection?) -> Unit,
    val region: (String?) -> Unit,
    val category: (String?) -> Unit,
    val sort: (RecipeSort) -> Unit,
    val tag: (String) -> Unit,
    val tagMode: (TagMode) -> Unit,
    val resetFilter: () -> Unit,
    val retry: () -> Unit,
)

/**
 * Everything the detail screen can ask for.
 *
 * The functions that share or save a file are called by the screen; the app
 * decides in [PhairCipeApp] whether a file has to be written first and on
 * which thread that happens.
 *
 * Usage: `RecipeDetailScreen(recipe, state, actions = DetailActions(back = ...))`.
 */
data class DetailActions(
    val back: () -> Unit,
    val openRecipe: (String) -> Unit,
    val servings: (Int) -> Unit,
    val toggleIngredient: (Int) -> Unit,
    val setAllIngredients: (Boolean) -> Unit,
    val toggleStep: (Int) -> Unit,
    val setAllSteps: (Boolean) -> Unit,
    val sidesEnabled: (Boolean) -> Unit,
    val savePdf: () -> Unit,
    val shareText: () -> Unit,
    val shareMail: () -> Unit,
    val copyText: () -> Unit,
    val sharePhoto: () -> Unit,
    val sharePdf: () -> Unit,
)
