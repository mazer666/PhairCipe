package com.phaircipe.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phaircipe.R
import com.phaircipe.core.domain.ProgressTracker
import com.phaircipe.core.domain.StepSegment
import com.phaircipe.core.model.Recipe
import com.phaircipe.ui.common.HighlightedStepText
import com.phaircipe.ui.common.SectionTitle

/**
 * The preparation steps: the number, the text with the ingredients
 * emphasised, and a checkbox per step.
 *
 * The texts are the segments of the annotator, so the quantities inside the
 * steps follow the chosen number of servings exactly like the ingredient list.
 *
 * Usage: `StepsSection(recipe, annotated, checked, actions.toggleStep, actions.setAllSteps)`.
 */
@Composable
fun StepsSection(
    recipe: Recipe,
    annotated: List<List<StepSegment>>,
    checked: Set<Int>,
    onToggle: (Int) -> Unit,
    onSetAll: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = ProgressTracker.stepProgress(recipe, checked)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.detail_steps))
        ProgressRow(
            text = pluralStringResource(
                R.plurals.steps_progress,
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
        recipe.steps.forEachIndexed { index, step ->
            if (step.group != currentGroup) {
                currentGroup = step.group
                val group = currentGroup
                if (group != null) {
                    Text(
                        text = group,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            StepRow(
                number = index + 1,
                segments = annotated.getOrNull(index).orEmpty(),
                done = index in checked,
                onToggle = { onToggle(index) },
            )
        }
    }
}

/** One step: checkbox, number and text. */
@Composable
private fun StepRow(
    number: Int,
    segments: List<StepSegment>,
    done: Boolean,
    onToggle: () -> Unit,
) {
    Row(verticalAlignment = Alignment.Top) {
        Checkbox(checked = done, onCheckedChange = { onToggle() })
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.padding(top = 4.dp).size(28.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        HighlightedStepText(
            segments = segments,
            modifier = Modifier.weight(1f).padding(start = 12.dp, top = 4.dp),
            done = done,
        )
    }
}
