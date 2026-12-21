package com.phaircipe.share

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.phaircipe.R
import com.phaircipe.core.domain.ShareLabels
import com.phaircipe.core.domain.ShareText
import com.phaircipe.core.model.Recipe
import com.phaircipe.data.RecipeLinks
import java.io.File

/**
 * Hands a recipe to other apps: the text, the photo or the PDF.
 *
 * The app has no network access of its own. A share leaves the device only
 * through the app the user picks in the share sheet, and the text contains the
 * address of the recipe in the Discophery web app.
 *
 * Every function here sends an intent or writes to the clipboard, so all of
 * them must be called on the main thread; the files themselves are written by
 * [com.phaircipe.data.RecipeExport] before the call. Each function returns
 * false when the device has no app for the request, so that the screen can say
 * so instead of failing silently.
 *
 * Usage: `RecipeShare(activity).shareText(recipe, servings, true, labels)`.
 */
class RecipeShare(private val context: Context) {

    /** Opens the share sheet with the recipe as text, in the words of [labels]. */
    fun shareText(recipe: Recipe, servings: Int, includeSides: Boolean, labels: ShareLabels): Boolean {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, recipe.title)
            putExtra(Intent.EXTRA_TEXT, text(recipe, servings, includeSides, labels))
        }
        return start(chooser(intent))
    }

    /**
     * Opens the mail app of the device with the recipe as the message.
     *
     * Subject and text are part of the address, as in the web app: many mail
     * apps read them from the `mailto:` URI and ignore the extras of an
     * ACTION_SENDTO intent.
     */
    fun sendMail(
        recipe: Recipe,
        servings: Int,
        includeSides: Boolean,
        labels: ShareLabels,
        subject: String,
    ): Boolean {
        val encodedSubject = Uri.encode(subject)
        val body = Uri.encode(text(recipe, servings, includeSides, labels))
        return start(Intent(Intent.ACTION_SENDTO, "mailto:?subject=$encodedSubject&body=$body".toUri()))
    }

    /** Copies the recipe text to the clipboard; false when the system refuses it. */
    fun copyText(recipe: Recipe, servings: Int, includeSides: Boolean, labels: ShareLabels): Boolean {
        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return false
        return try {
            val text = text(recipe, servings, includeSides, labels)
            clipboard.setPrimaryClip(ClipData.newPlainText(recipe.title, text))
            true
        } catch (error: SecurityException) {
            false
        }
    }

    /** Opens the share sheet with the photo of the recipe. */
    fun sharePhoto(
        file: File,
        recipe: Recipe,
        servings: Int,
        includeSides: Boolean,
        labels: ShareLabels,
    ): Boolean = shareFile(file, "image/jpeg", recipe, servings, includeSides, labels)

    /** Opens the share sheet with the PDF of the recipe. */
    fun sharePdf(
        file: File,
        recipe: Recipe,
        servings: Int,
        includeSides: Boolean,
        labels: ShareLabels,
    ): Boolean = shareFile(file, "application/pdf", recipe, servings, includeSides, labels)

    private fun shareFile(
        file: File,
        mimeType: String,
        recipe: Recipe,
        servings: Int,
        includeSides: Boolean,
        labels: ShareLabels,
    ): Boolean {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, recipe.title)
            putExtra(Intent.EXTRA_TEXT, text(recipe, servings, includeSides, labels))
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(recipe.title, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return start(chooser(intent))
    }

    private fun chooser(intent: Intent): Intent =
        Intent.createChooser(intent, context.getString(R.string.share_chooser_title))

    private fun text(recipe: Recipe, servings: Int, includeSides: Boolean, labels: ShareLabels): String =
        ShareText.build(recipe, servings, RecipeLinks.webUrl(recipe), includeSides, labels)

    private fun start(intent: Intent): Boolean = try {
        context.startActivity(intent)
        true
    } catch (error: ActivityNotFoundException) {
        false
    }
}
