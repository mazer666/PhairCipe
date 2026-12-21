package com.phaircipe.ui.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.phaircipe.core.domain.StepSegment

/**
 * One preparation step as text: the ingredients of the recipe are emphasised,
 * and the first mention of an ingredient carries its scaled quantity.
 *
 * The segments come from [com.phaircipe.core.domain.StepAnnotator], so the
 * interface shows exactly what the rule produces — the rule itself is tested
 * in the core module.
 *
 * A step that is done is struck through.
 *
 * Usage: `HighlightedStepText(StepAnnotator.annotateSteps(recipe, servings)[index], done)`.
 */
@Composable
fun HighlightedStepText(segments: List<StepSegment>, modifier: Modifier = Modifier, done: Boolean = false) {
    val accent = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val text = buildAnnotatedString {
        for (segment in segments) {
            if (segment.highlighted) {
                withStyle(SpanStyle(color = accent, fontWeight = FontWeight.SemiBold)) {
                    append(segment.text)
                }
            } else {
                append(segment.text)
            }
            val amount = segment.amount
            if (!amount.isNullOrEmpty()) {
                withStyle(SpanStyle(color = muted)) { append(" ($amount)") }
            }
        }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
        modifier = modifier,
    )
}
