package com.phaircipe.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.phaircipe.R
import com.phaircipe.core.domain.AmountFormatter
import com.phaircipe.core.domain.ProgressTracker
import com.phaircipe.core.model.Ingredient
import com.phaircipe.core.model.Recipe
import com.phaircipe.ui.common.SectionTitle

/**
 * The ingredients of the recipe: the quantity for the chosen number of
 * servings, the name, and a checkbox per line.
 *
 * A line whose quantity was reconstructed is printed in italics, and the list
 * says so once below the last line. A checked line is struck through.
 *
 * Usage: `IngredientsSection(recipe, factor, checked, actions.toggleIngredient, actions.setAllIngredients)`.
 */
@Composable
fun IngredientsSection(
    recipe: Recipe,
    factor: Double,
    checked: Set<Int>,
    onToggle: (Int) -> Unit,
    onSetAll: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = ProgressTracker.ingredientProgress(recipe, checked)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(stringResource(R.string.detail_ingredients))
        ProgressRow(
            text = pluralStringResource(
                R.plurals.ingredients_progress,
                progress.total,
                progress.done,
                progress.total,
            ),
            canCheckAll = progress.done < progress.total,
            canReset = progress.done > 0,
            onCheckAll = { onSetAll(true) },
            onReset = { onSetAll(false) },
        )
        var currentGroup: String? = null
        recipe.ingredients.forEachIndexed { index, ingredient ->
            if (ingredient.group != currentGroup) {
                currentGroup = ingredient.group
                val group = currentGroup
                if (group != null) {
                    Text(
                        text = group,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            IngredientRow(
                ingredient = ingredient,
                factor = factor,
                done = index in checked,
                onToggle = { onToggle(index) },
            )
        }
        if (recipe.ingredients.any { it.estimated }) {
            Text(
                text = stringResource(R.string.ingredient_estimated_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

/** One line of the ingredient list. */
@Composable
private fun IngredientRow(
    ingredient: Ingredient,
    factor: Double,
    done: Boolean,
    onToggle: () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val decoration = if (done) TextDecoration.LineThrough else TextDecoration.None
    val label = buildAnnotatedString {
        append(ingredient.item)
        val note = ingredient.note
        if (!note.isNullOrEmpty()) {
            withStyle(SpanStyle(color = muted)) { append(" $note") }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = done, onCheckedChange = { onToggle() })
        Text(
            text = AmountFormatter.amountColumn(ingredient, factor),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            fontStyle = if (ingredient.estimated) FontStyle.Italic else FontStyle.Normal,
            textDecoration = decoration,
            modifier = Modifier.width(96.dp),
        )
        Text(text = label, style = MaterialTheme.typography.bodyLarge, textDecoration = decoration)
    }
}
