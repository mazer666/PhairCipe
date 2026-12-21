package com.phaircipe.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.phaircipe.R
import com.phaircipe.core.domain.Sides
import com.phaircipe.core.model.Recipe
import com.phaircipe.ui.common.SectionTitle

/**
 * The side dishes and sauces of a recipe, with the switch that shows or hides
 * them in every recipe.
 *
 * A side that exists as a recipe of its own is a link to that recipe, so the
 * user can go from the main dish to the sauce and back.
 *
 * Usage: `SidesSection(recipe, state.cooking.sidesEnabled, state.accessoryRecipes, ...)`.
 */
@Composable
fun SidesSection(
    recipe: Recipe,
    enabled: Boolean,
    accessories: Map<String, Recipe>,
    onEnabledChange: (Boolean) -> Unit,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = Sides.sideItems(recipe)
    if (items.isEmpty()) return
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(
                text = stringResource(R.string.detail_sides),
                modifier = Modifier.weight(1f),
            )
            val toggleDescription = stringResource(R.string.sides_toggle_description)
            TextButton(
                onClick = { onEnabledChange(!enabled) },
                modifier = Modifier.semantics { contentDescription = toggleDescription },
            ) {
                Text(stringResource(if (enabled) R.string.sides_hide else R.string.sides_show))
            }
        }
        if (enabled) {
            for (item in items) {
                val accessory = Sides.accessoryFor(item, accessories)
                if (accessory != null) {
                    val openDescription = stringResource(R.string.side_open, accessory.title)
                    TextButton(
                        onClick = { onOpen(accessory.id) },
                        modifier = Modifier.semantics { contentDescription = openDescription },
                    ) { Text(item) }
                } else {
                    Text(text = item, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

/**
 * The recipes that use this accessory as a side dish.
 *
 * A side that is used in very many recipes would fill the screen; the list
 * shows the first [MAX_SHOWN] and says how many more there are.
 *
 * Usage: `UsedInSection(state.usedIn, actions.openRecipe)`.
 */
@Composable
fun UsedInSection(
    usedIn: List<Recipe>,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (usedIn.isEmpty()) return
    val shown = usedIn.take(MAX_SHOWN)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(stringResource(R.string.detail_used_in))
        for (parent in shown) {
            TextButton(onClick = { onOpen(parent.id) }) { Text(parent.title) }
        }
        if (usedIn.size > shown.size) {
            Text(
                text = pluralStringResource(
                    R.plurals.used_in_more,
                    usedIn.size - shown.size,
                    usedIn.size - shown.size,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** How many recipes the "used in" list shows. */
private const val MAX_SHOWN = 8
