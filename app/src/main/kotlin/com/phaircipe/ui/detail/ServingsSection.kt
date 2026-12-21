package com.phaircipe.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalIconButton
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
import com.phaircipe.core.domain.AmountFormatter
import com.phaircipe.core.model.Recipe
import com.phaircipe.ui.common.SectionTitle

/**
 * The number of servings: one stepper, the way back to the recipe's own
 * number, and the note when that number was estimated.
 *
 * A value of zero removes the choice, so the recipe falls back to its own
 * number of servings — that is what the reset button sends.
 *
 * Usage: `ServingsSection(recipe, servings, actions.servings)`.
 */
@Composable
fun ServingsSection(
    recipe: Recipe,
    servings: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(stringResource(R.string.detail_servings))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val lessDescription = stringResource(R.string.servings_minus)
            val moreDescription = stringResource(R.string.servings_plus)
            FilledTonalIconButton(
                onClick = { onChange(servings - 1) },
                enabled = servings > 1,
                modifier = Modifier.semantics { contentDescription = lessDescription },
            ) {
                Text(text = MINUS, style = MaterialTheme.typography.titleLarge)
            }
            Text(
                text = pluralStringResource(R.plurals.portions, servings, servings),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            FilledTonalIconButton(
                onClick = { onChange(servings + 1) },
                enabled = servings < AmountFormatter.MAX_SERVINGS,
                modifier = Modifier.semantics { contentDescription = moreDescription },
            ) {
                Text(text = PLUS, style = MaterialTheme.typography.titleLarge)
            }
            if (servings != recipe.servings) {
                TextButton(onClick = { onChange(0) }) {
                    Text(
                        text = stringResource(
                            R.string.servings_reset,
                            pluralStringResource(R.plurals.portions, recipe.servings, recipe.servings),
                        ),
                    )
                }
            }
        }
        val note = when {
            recipe.servingsEstimated -> stringResource(R.string.servings_estimated) +
                (recipe.servingsNote?.let { " $it" } ?: "")
            else -> recipe.servingsNote.orEmpty()
        }
        if (note.isNotEmpty()) {
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** The minus sign of the stepper; the icon set has no matching icon. */
private const val MINUS = "\u2212"

/** The plus sign of the stepper. */
private const val PLUS = "+"
