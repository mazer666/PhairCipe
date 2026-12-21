package com.phaircipe.ui.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.phaircipe.R
import kotlinx.coroutines.delay

/**
 * The search field above the list.
 *
 * The field keeps its own text so that typing is never delayed by the store:
 * the text is handed over [DEBOUNCE_MILLIS] after the last keystroke. A filter
 * that changes from outside (the reset button) replaces the text.
 *
 * Usage: `SearchField(state.filter.query, actions.query)`.
 */
@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by rememberSaveable { mutableStateOf(query) }

    // The query this field last saw. Only a query that really changed replaces
    // the text: after a rotation the restored text of a keystroke that had not
    // reached the store yet would otherwise be overwritten by the old query.
    var lastQuery by rememberSaveable { mutableStateOf(query) }

    LaunchedEffect(query) {
        if (query == lastQuery) return@LaunchedEffect
        lastQuery = query
        if (query != text) text = query
    }
    LaunchedEffect(text) {
        if (text == query) return@LaunchedEffect
        delay(DEBOUNCE_MILLIS)
        onQueryChange(text)
    }

    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        label = { Text(stringResource(R.string.search_label)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (text.isNotEmpty()) {
                IconButton(onClick = { text = "" }) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.search_clear))
                }
            }
        },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
}

/** How long the field waits after the last keystroke before it searches. */
private const val DEBOUNCE_MILLIS = 250L
