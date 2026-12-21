package com.phaircipe.ui.detail

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.phaircipe.R
import com.phaircipe.core.domain.AmountFormatter
import com.phaircipe.core.domain.RecipeQuery
import com.phaircipe.core.domain.RecipeVocabulary
import com.phaircipe.core.domain.StepAnnotator
import com.phaircipe.core.model.ImageSource
import com.phaircipe.core.model.Recipe
import com.phaircipe.ui.DetailActions
import com.phaircipe.ui.RecipesUiState
import com.phaircipe.ui.common.NoteBox
import com.phaircipe.ui.common.RecipeImage

/**
 * The open recipe: photo, facts, servings, ingredients, steps, side dishes,
 * notes and the actions that save or share it.
 *
 * Everything that depends on the chosen number of servings — the quantities of
 * the ingredients and the annotations inside the steps — is computed from
 * [RecipesUiState.cooking], so the screen shows exactly what is stored.
 *
 * Usage: `RecipeDetailScreen(recipe, state, snackbarHostState, actions)`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipe: Recipe,
    state: RecipesUiState,
    snackbarHostState: SnackbarHostState,
    actions: DetailActions,
) {
    val servings = state.cooking.servingsFor(recipe)
    val factor = AmountFormatter.servingsFactor(recipe, servings)
    val annotated = remember(recipe, servings) { StepAnnotator.annotateSteps(recipe, servings) }
    val checkedIngredients = state.cooking.ingredientsOf(recipe.id)
    val checkedSteps = state.cooking.stepsOf(recipe.id)
    val previousTitle = state.previousRecipeTitle
    val listState = rememberLazyListState()

    // A side dish opens in the same screen, so the list keeps its position
    // unless the recipe changes: a new recipe starts at the top.
    LaunchedEffect(recipe.id) { listState.scrollToItem(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = recipe.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = actions.back) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (previousTitle == null) {
                                stringResource(R.string.back_to_list)
                            } else {
                                stringResource(R.string.back_to_recipe, previousTitle)
                            },
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (previousTitle != null) {
                item { BackLink(previousTitle, actions.back) }
            }
            item { RecipeImage(recipe = recipe, modifier = Modifier.fillMaxWidth().height(220.dp)) }
            item { RecipeBadges(recipe) }
            if (recipe.hasIntro()) {
                item { RecipeIntro(recipe) }
            }
            item { ServingsSection(recipe = recipe, servings = servings, onChange = actions.servings) }
            item {
                IngredientsSection(
                    recipe = recipe,
                    factor = factor,
                    checked = checkedIngredients,
                    onToggle = actions.toggleIngredient,
                    onSetAll = actions.setAllIngredients,
                )
            }
            item {
                StepsSection(
                    recipe = recipe,
                    annotated = annotated,
                    checked = checkedSteps,
                    onToggle = actions.toggleStep,
                    onSetAll = actions.setAllSteps,
                )
            }
            if (recipe.sides.isNotEmpty()) {
                item {
                    SidesSection(
                        recipe = recipe,
                        enabled = state.cooking.sidesEnabled,
                        accessories = state.accessoryRecipes,
                        onEnabledChange = actions.sidesEnabled,
                        onOpen = actions.openRecipe,
                    )
                }
            }
            if (state.usedIn.isNotEmpty() && ACCESSORY_TAG in recipe.tags) {
                item { UsedInSection(usedIn = state.usedIn, onOpen = actions.openRecipe) }
            }
            if (recipe.dataNotes.isNotEmpty() || recipe.sourceLabel != null) {
                item { RecipeNotes(recipe) }
            }
            item { RecipeActionsRow(actions) }
        }
    }
}

/** The way back to the recipe the user came from. */
@Composable
private fun BackLink(title: String, onBack: () -> Unit) {
    TextButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
        Text(
            text = stringResource(R.string.back_to_recipe, title),
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

/** The collection, the region and category, the tags and the note on the photo. */
@Composable
private fun RecipeBadges(recipe: Recipe) {
    val description = RecipeQuery.describe(recipe)
    val badges = buildList {
        // The collection is only shown when it is not already part of the description.
        if (!description.contains(recipe.collection.label)) add(recipe.collection.label)
        add(description)
        for (tag in recipe.tags) add(RecipeVocabulary.tagLabel(tag))
        if (recipe.imageSource == ImageSource.AI) add(stringResource(R.string.photo_ai))
    }
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (badge in badges) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

/** The description, the additional facts and the tip. */
@Composable
private fun RecipeIntro(recipe: Recipe) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val description = recipe.description
        if (!description.isNullOrEmpty()) {
            Text(text = description, style = MaterialTheme.typography.bodyLarge)
        }
        if (recipe.details.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (detail in recipe.details) {
                    Row {
                        Text(
                            text = detail.label,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.width(140.dp),
                        )
                        Text(text = detail.value, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        val tip = recipe.tip
        if (!tip.isNullOrEmpty()) {
            NoteBox(title = stringResource(R.string.detail_tip), lines = listOf(tip))
        }
    }
}

/** The notes on the data of the recipe and its source. */
@Composable
private fun RecipeNotes(recipe: Recipe) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (recipe.dataNotes.isNotEmpty()) {
            NoteBox(title = stringResource(R.string.detail_data_notes), lines = recipe.dataNotes)
        }
        val source = recipe.sourceLabel
        if (source != null) {
            Text(
                text = source,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** True when the recipe has a description, additional facts or a tip. */
private fun Recipe.hasIntro(): Boolean =
    !description.isNullOrEmpty() || details.isNotEmpty() || !tip.isNullOrEmpty()

/** The tag of the accessory recipes: a side dish, a sauce or a dip. */
private const val ACCESSORY_TAG = "zubehör"
