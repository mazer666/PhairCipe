package com.phaircipe.ui.detail

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.phaircipe.R

/**
 * The line above a checkable list: how much is done, and the two buttons that
 * check everything or reset it.
 *
 * Usage: `ProgressRow(text, canCheckAll = done < total, canReset = done > 0, ...)`.
 */
@Composable
fun ProgressRow(
    text: String,
    canCheckAll: Boolean,
    canReset: Boolean,
    onCheckAll: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (canCheckAll) {
            TextButton(onClick = onCheckAll) { Text(stringResource(R.string.check_all)) }
        }
        if (canReset) {
            TextButton(onClick = onReset) { Text(stringResource(R.string.uncheck_all)) }
        }
    }
}
