package com.phaircipe.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phaircipe.R
import com.phaircipe.core.domain.ProgressTracker
import com.phaircipe.core.domain.RecipeQuery
import com.phaircipe.core.domain.RecipeVocabulary
import com.phaircipe.core.model.Recipe
import com.phaircipe.core.state.CookingState
import com.phaircipe.ui.common.RecipeImage

/**
 * One recipe in the list.
 *
 * The card shows the photo, the title, the region and the category, the number
 * of servings the user chose, and how many steps are already done.
 *
 * Usage: `RecipeCard(recipe, state.cooking, actions.openRecipe)`.
 */
@Composable
fun RecipeCard(
    recipe: Recipe,
    cooking: CookingState,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val servings = cooking.servingsFor(recipe)
    val progress = ProgressTracker.stepProgress(recipe, cooking.stepsOf(recipe.id))
    val portions = pluralStringResource(R.plurals.portions, servings, servings)
    // "approx." belongs to the estimate of the recipe, not to a number the
    // user chose: the web app adds it only while the servings are the original
    // ones. The card shows the region, the category and the first two tags.
    val estimated = recipe.servingsEstimated && servings == recipe.servings
    val meta = (listOf(RecipeQuery.describe(recipe)) + recipe.tags.take(2).map { RecipeVocabulary.tagLabel(it) })
        .joinToString(" · ")
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpen(recipe.id) },
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RecipeImage(
                recipe = recipe,
                modifier = Modifier.size(88.dp).clip(RoundedCornerShape(12.dp)),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(text = recipe.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (estimated) stringResource(R.string.servings_approx, portions) else portions,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (progress.done > 0) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.card_progress,
                            progress.total,
                            progress.done,
                            progress.total,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
