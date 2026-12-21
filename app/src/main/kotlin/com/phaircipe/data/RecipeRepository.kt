package com.phaircipe.data

import android.content.res.AssetManager
import com.phaircipe.core.data.RecipeDatasetParser
import com.phaircipe.core.model.RecipeData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Where the app gets its recipes from.
 *
 * The interface exists so that the controller can be tested with a dataset
 * that is read from memory; the app itself reads the assets.
 *
 * Usage: `val data = repository.load()`.
 */
interface RecipeRepository {
    /**
     * The dataset. The first call reads it; every later call returns the same
     * instance. A dataset that cannot be read or does not match the format
     * throws [com.phaircipe.core.data.DatasetException] or an [IOException].
     */
    suspend fun load(): RecipeData
}

/**
 * Reads the dataset that is shipped in the assets of the app.
 *
 * The file is parsed once and kept in memory: the list is filtered and sorted
 * on every keystroke, so reading the file again would be wasted work.
 *
 * Usage: `AssetRecipeRepository(context.assets).load()`.
 */
class AssetRecipeRepository(private val assets: AssetManager) : RecipeRepository {
    private val mutex = Mutex()

    @Volatile
    private var cached: RecipeData? = null

    override suspend fun load(): RecipeData {
        cached?.let { return it }
        return mutex.withLock {
            cached ?: readFromAssets().also { cached = it }
        }
    }

    /** Reads and parses the file off the main thread. */
    private suspend fun readFromAssets(): RecipeData = withContext(Dispatchers.IO) {
        val text = assets.open(DATASET_PATH).bufferedReader(Charsets.UTF_8).use { reader ->
            reader.readText()
        }
        RecipeDatasetParser.parse(text)
    }

    /** The constants of the repository. */
    private companion object {
        /** The path of the dataset inside the assets. */
        const val DATASET_PATH = "data/recipes.json"
    }
}
