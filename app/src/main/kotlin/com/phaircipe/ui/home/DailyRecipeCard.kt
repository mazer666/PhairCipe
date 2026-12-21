package com.phaircipe.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phaircipe.R
import com.phaircipe.core.domain.RecipeQuery
import com.phaircipe.core.model.Recipe
import com.phaircipe.ui.common.RecipeImage

/**
 * The recipe of the day.
 *
 * The suggestion is the same on every start of the app on the same day, and it
 * is the same recipe the Discophery web app shows (see
 * [com.phaircipe.core.domain.DailyRecipePicker]). "Roll again" draws another
 * recipe and keeps it for the rest of the day.
 *
 * Usage: `DailyRecipeCard(state.daily, actions.openRecipe, actions.reroll)`.
 */
@Composable
fun DailyRecipeCard(
    recipe: Recipe?,
    onOpen: (String) -> Unit,
    onReroll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (recipe == null) return
    // The suggestion shows the servings of the recipe itself, as the web app
    // does — the number the user chose in the detail view does not belong here.
    val portions = pluralStringResource(R.plurals.portions, recipe.servings, recipe.servings)
    val servingsLabel = if (recipe.servingsEstimated) {
        stringResource(R.string.servings_approx, portions)
    } else {
        portions
    }
    val meta = "${RecipeQuery.describe(recipe)} · $servingsLabel"
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .clickable { onOpen(recipe.id) }
                .padding(bottom = 8.dp),
        ) {
            RecipeImage(
                recipe = recipe,
                modifier = Modifier.fillMaxWidth().height(180.dp),
            )
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.daily_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(text = recipe.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onReroll) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Text(
                        text = stringResource(R.string.daily_reroll),
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}
