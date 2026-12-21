package com.phaircipe.data

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.phaircipe.core.model.Recipe
import java.io.IOException

/**
 * Reads the photos of the recipes from the assets.
 *
 * A photo is decoded at most [MAX_WIDTH] pixels wide: the PDF prints it about
 * 360 pixels wide and a share sheet shows it on a phone screen, so a larger
 * bitmap would only cost memory.
 *
 * Usage: `val bitmap = RecipePhotos(assets).decode(recipe)`.
 */
class RecipePhotos(private val assets: AssetManager) {

    /**
     * The photo of [recipe]. The name of the photo is checked by the dataset
     * parser, so it always names a file in the photo directory of the assets.
     * Call this off the main thread.
     */
    fun decode(recipe: Recipe): Bitmap {
        val path = PHOTO_DIRECTORY + recipe.image
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        assets.open(path).use { stream -> BitmapFactory.decodeStream(stream, null, bounds) }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize(bounds.outWidth)
        }
        return assets.open(path).use { stream -> BitmapFactory.decodeStream(stream, null, options) }
            ?: throw IOException("The photo $path could not be decoded")
    }

    /** The largest power of two that brings [width] down to [MAX_WIDTH]. */
    private fun sampleSize(width: Int): Int {
        var sample = 1
        while (width / sample > MAX_WIDTH) sample *= 2
        return sample
    }

    /** The constants of the photo reader. */
    companion object {
        /** The directory of the photos inside the assets. */
        const val PHOTO_DIRECTORY = "recipes/"

        /** The widest bitmap the app decodes. */
        const val MAX_WIDTH = 1400
    }
}
