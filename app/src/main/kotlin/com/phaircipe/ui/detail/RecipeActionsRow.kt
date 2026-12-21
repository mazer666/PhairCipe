package com.phaircipe.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phaircipe.R
import com.phaircipe.ui.DetailActions

/**
 * The actions below the recipe: save it as a PDF, and the share menu.
 *
 * The menu offers what the share sheet of the device can do: send the text,
 * send it by mail, copy it, share the photo or share the PDF. The web app has
 * an entry for WhatsApp of its own; on Android the share sheet already lists
 * every app that can take the text, so no app is addressed directly.
 *
 * Usage: `RecipeActionsRow(actions)`.
 */
@Composable
fun RecipeActionsRow(actions: DetailActions, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(onClick = actions.savePdf, modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.action_save_pdf))
        }
        ShareMenu(actions)
    }
}

/** The button that opens the share menu. */
@Composable
private fun ShareMenu(actions: DetailActions) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Icon(Icons.Default.Share, contentDescription = null)
            Text(
                text = stringResource(R.string.action_share),
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ShareItem(R.string.share_text, actions.shareText) { expanded = false }
            ShareItem(R.string.share_mail, actions.shareMail) { expanded = false }
            ShareItem(R.string.share_copy, actions.copyText) { expanded = false }
            ShareItem(R.string.share_photo, actions.sharePhoto) { expanded = false }
            ShareItem(R.string.share_pdf, actions.sharePdf) { expanded = false }
        }
    }
}

/** One entry of the share menu. */
@Composable
private fun ShareItem(labelId: Int, action: () -> Unit, close: () -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(labelId)) },
        onClick = {
            close()
            action()
        },
    )
}
