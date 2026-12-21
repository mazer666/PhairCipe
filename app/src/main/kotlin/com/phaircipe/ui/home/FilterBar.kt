package com.phaircipe.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.phaircipe.R
import com.phaircipe.core.domain.RecipeVocabulary
import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeSort
import com.phaircipe.core.model.TagMode
import com.phaircipe.ui.HomeActions
import com.phaircipe.ui.RecipesUiState

/**
 * The filter of the list: collection, region, category, sort order and tags.
 *
 * Every choice is written to the store by [HomeActions]; the list itself is
 * derived from the stored filter, so the bar never holds a second copy of it.
 * A tag without a hit in the current selection is hidden, unless it is
 * selected — otherwise a selected tag could become invisible while it still
 * restricts the list.
 *
 * Usage: `FilterBar(state, actions)`.
 */
@Composable
fun FilterBar(state: RecipesUiState, actions: HomeActions, modifier: Modifier = Modifier) {
    val filter = state.filter
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = filter.collection == null,
                    onClick = { actions.collection(null) },
                    label = { Text(stringResource(R.string.collection_all)) },
                )
            }
            items(RecipeCollection.ORDER, key = { it.id }) { collection ->
                FilterChip(
                    selected = filter.collection == collection,
                    onClick = { actions.collection(collection) },
                    label = { Text(collection.label) },
                )
            }
        }

        // The three menus share the width of the row: a long German label is
        // shortened with an ellipsis instead of pushing a button out of the
        // screen.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OptionMenu(
                modifier = Modifier.weight(1f),
                label = filter.region ?: stringResource(R.string.region_all),
                entries = listOf<Pair<String?, String>>(
                    null to stringResource(R.string.region_all),
                ) + state.regions.map { it to it },
                onPick = actions.region,
            )
            OptionMenu(
                modifier = Modifier.weight(1f),
                label = filter.category ?: stringResource(R.string.category_all),
                entries = listOf<Pair<String?, String>>(
                    null to stringResource(R.string.category_all),
                ) + state.categories.map { it to it },
                onPick = actions.category,
            )
            OptionMenu(
                modifier = Modifier.weight(1f),
                label = stringResource(
                    if (filter.sort == RecipeSort.TITLE) R.string.sort_title else R.string.sort_category,
                ),
                entries = listOf(
                    RecipeSort.CATEGORY.name to stringResource(R.string.sort_category),
                    RecipeSort.TITLE.name to stringResource(R.string.sort_title),
                ),
                onPick = { name ->
                    actions.sort(if (name == RecipeSort.TITLE.name) RecipeSort.TITLE else RecipeSort.CATEGORY)
                },
            )
        }

        // A tag without a hit in the current selection is left out of the row
        // altogether — an empty slot would leave a gap between two chips.
        val visibleTags = RecipeVocabulary.TAG_ORDER.filter { tag ->
            (state.tagCounts[tag] ?: 0) > 0 || tag in filter.tags
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
        ) {
            items(visibleTags, key = { it }) { tag ->
                FilterChip(
                    selected = tag in filter.tags,
                    onClick = { actions.tag(tag) },
                    label = { Text("${RecipeVocabulary.tagLabel(tag)} (${state.tagCounts[tag] ?: 0})") },
                )
            }
        }

        if (filter.tags.size > 1) {
            val modeDescription = stringResource(R.string.tag_mode_description)
            TextButton(
                onClick = { actions.tagMode(toggled(filter.tagMode)) },
                modifier = Modifier.semantics { contentDescription = modeDescription },
            ) {
                Text(
                    text = stringResource(
                        if (filter.tagMode == TagMode.ALL) R.string.tag_mode_all else R.string.tag_mode_any,
                    ),
                )
            }
        }

        if (!filter.isEmpty) {
            TextButton(onClick = actions.resetFilter) {
                Text(
                    text = stringResource(R.string.filter_reset),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

/** The other tag mode: the button switches between "any" and "all". */
private fun toggled(mode: TagMode): TagMode = if (mode == TagMode.ALL) TagMode.ANY else TagMode.ALL

/** A button that opens a menu of options; null is the "all" option. */
@Composable
private fun OptionMenu(
    label: String,
    entries: List<Pair<String?, String>>,
    onPick: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            for ((value, text) in entries) {
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        expanded = false
                        onPick(value)
                    },
                )
            }
        }
    }
}
