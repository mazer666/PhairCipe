package com.phaircipe.data

import android.content.Context
import android.graphics.Bitmap
import com.phaircipe.core.model.Recipe
import com.phaircipe.pdf.PdfLabels
import com.phaircipe.pdf.RecipePdfWriter
import java.io.File
import java.io.OutputStream

/**
 * Writes the files that leave the app: the PDF of a recipe and its photo.
 *
 * A file that is shared is written into the share directory of the cache and
 * handed to the share sheet through a FileProvider; the directory is emptied
 * when the app starts, so nothing stays behind. A PDF that the user saves is
 * written straight into the document they picked, and no copy is kept.
 *
 * Every function here reads and writes files: call them off the main thread.
 *
 * Usage: `val file = RecipeExport(context, photos).pdfFile(recipe, servings, true, labels)`.
 */
class RecipeExport(context: Context, photos: RecipePhotos) {
    private val cacheDirectory = context.applicationContext.cacheDir
    private val photos = photos
    private val pdfWriter = RecipePdfWriter(photos)

    /** Writes the PDF of [recipe] into [output], in the words of [labels], and returns the number of pages. */
    fun writePdf(
        recipe: Recipe,
        servings: Int,
        includeSides: Boolean,
        labels: PdfLabels,
        output: OutputStream,
    ): Int = pdfWriter.write(recipe, servings, RecipeLinks.webUrl(recipe), includeSides, labels, output)

    /** The PDF of [recipe] as a file in the share directory. */
    fun pdfFile(recipe: Recipe, servings: Int, includeSides: Boolean, labels: PdfLabels): File {
        val file = sharedFile(recipe, "pdf")
        file.outputStream().use { output -> writePdf(recipe, servings, includeSides, labels, output) }
        return file
    }

    /**
     * The photo of [recipe] as a JPEG in the share directory. The assets hold
     * WebP, which many apps on Android cannot display; JPEG is understood
     * everywhere.
     */
    fun photoFile(recipe: Recipe): File {
        val file = sharedFile(recipe, "jpg")
        val bitmap = photos.decode(recipe)
        try {
            file.outputStream().use { output -> bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output) }
        } finally {
            bitmap.recycle()
        }
        return file
    }

    /** Removes every file that an earlier share left in the cache. */
    fun clearSharedFiles() {
        sharedDirectory().listFiles()?.forEach { it.delete() }
    }

    private fun sharedDirectory(): File = File(cacheDirectory, SHARE_DIRECTORY).apply { mkdirs() }

    private fun sharedFile(recipe: Recipe, extension: String): File =
        File(sharedDirectory(), "${recipe.id}.$extension")

    /** The constants of the export: where a shared file lies and how it is written. */
    private companion object {
        /** The only directory the FileProvider of the app may read from. */
        const val SHARE_DIRECTORY = "share"

        /** The JPEG quality of a shared photo. */
        const val JPEG_QUALITY = 88
    }
}
