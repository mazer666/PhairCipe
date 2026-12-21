package com.phaircipe.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.phaircipe.R
import com.phaircipe.ui.HomeActions
import com.phaircipe.ui.RecipesUiState

/**
 * The home screen: the recipe of the day, the filter and the list.
 *
 * The screen shows [RecipesUiState] and nothing else; the list it shows is the
 * one the state derived from the filter, so the two can never disagree.
 *
 * Usage: `HomeScreen(state, snackbarHostState, actions)`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: RecipesUiState,
    snackbarHostState: SnackbarHostState,
    actions: HomeActions,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.home_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when {
            state.loading -> StatusBox(modifier) {
                CircularProgressIndicator()
                Text(stringResource(R.string.loading))
            }
            state.errorMessage != null -> StatusBox(modifier) {
                Text(
                    text = stringResource(R.string.load_failed),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = state.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Button(onClick = actions.retry) { Text(stringResource(R.string.retry)) }
            }
            else -> Column(modifier = modifier.fillMaxSize()) {
                SearchField(
                    query = state.filter.query,
                    onQueryChange = actions.query,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        DailyRecipeCard(
                            recipe = state.daily,
                            onOpen = actions.openRecipe,
                            onReroll = actions.reroll,
                        )
                    }
                    item { FilterBar(state = state, actions = actions) }
                    item {
                        Text(
                            text = pluralStringResource(
                                R.plurals.list_count,
                                state.totalCount,
                                state.visible.size,
                                state.totalCount,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(items = state.visible, key = { it.id }) { recipe ->
                        RecipeCard(
                            recipe = recipe,
                            cooking = state.cooking,
                            onOpen = actions.openRecipe,
                        )
                    }
                    if (state.visible.isEmpty()) {
                        item { EmptyList(onReset = actions.resetFilter) }
                    }
                }
            }
        }
    }
}

/** A centred message with an optional action: loading and failure. */
@Composable
private fun StatusBox(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(32.dp),
        ) {
            content()
        }
    }
}

/** The message that is shown when no recipe passes the filter. */
@Composable
private fun EmptyList(onReset: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.list_empty_title),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onReset) { Text(stringResource(R.string.list_empty_action)) }
    }
}
