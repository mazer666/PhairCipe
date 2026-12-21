package com.phaircipe.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeFilter
import com.phaircipe.core.model.RecipeSort
import com.phaircipe.core.model.TagMode
import com.phaircipe.core.state.CookingState
import com.phaircipe.core.state.CookingStateCodec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * What the user has done in the app, and the filter of the list.
 *
 * The interface exposes cold flows and suspending writes, so that a test can
 * replace the store with values in memory. Both writes take a transform that
 * runs inside the write: two changes that overlap — two tags tapped in quick
 * succession — cannot lose one, because the second one reads what the first
 * one wrote.
 *
 * Usage: `store.updateCooking { it.withToggledStep(recipe, index) }`.
 */
interface AppStateStore {
    /** The cooking state, as it is stored. */
    val cooking: Flow<CookingState>

    /** The filter of the list, as it is stored. */
    val filter: Flow<RecipeFilter>

    /**
     * Replaces the cooking state by the result of [transform]. The transform
     * runs inside the write, so that two writes in a row cannot lose one.
     */
    suspend fun updateCooking(transform: (CookingState) -> CookingState)

    /**
     * Replaces the filter by the result of [transform]. The transform runs
     * inside the write, so that two filter changes in a row cannot lose one.
     */
    suspend fun updateFilter(transform: (RecipeFilter) -> RecipeFilter)
}

/** The single DataStore of the app, in the app sandbox. */
private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "phaircipe_state",
    // A file that cannot be parsed is replaced by the empty state. Without
    // this handler DataStore throws on the next write, which would crash the
    // app instead of starting it with a fresh state.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/**
 * The store that keeps the state in a Preferences DataStore on the device.
 *
 * Nothing leaves the device: the file lies in the sandbox of the app, and a
 * backup contains the same file (see `res/xml/backup_rules.xml`).
 *
 * A damaged file is replaced by the empty preferences, so that it cannot keep
 * the app from starting; a write that fails for another reason (a full disk,
 * for example) throws an [IOException], which the view model turns into a
 * message instead of letting it crash the app.
 *
 * Usage: `DataStoreAppStateStore(context.applicationContext)`.
 */
class DataStoreAppStateStore(context: Context) : AppStateStore {
    private val dataStore = context.applicationContext.appDataStore

    private val preferences: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    override val cooking: Flow<CookingState> = preferences.map { stored ->
        CookingStateCodec.decode(stored[COOKING].orEmpty())
    }

    override val filter: Flow<RecipeFilter> = preferences.map { stored -> decodeFilter(stored) }

    override suspend fun updateCooking(transform: (CookingState) -> CookingState) {
        dataStore.edit { stored ->
            val current = CookingStateCodec.decode(stored[COOKING].orEmpty())
            stored[COOKING] = CookingStateCodec.encode(transform(current))
        }
    }

    override suspend fun updateFilter(transform: (RecipeFilter) -> RecipeFilter) {
        dataStore.edit { stored -> writeFilter(stored, transform(decodeFilter(stored))) }
    }

    private fun decodeFilter(stored: Preferences): RecipeFilter = RecipeFilter(
        query = stored[QUERY].orEmpty(),
        collection = RecipeCollection.ORDER.firstOrNull { it.id == stored[COLLECTION] },
        region = stored[REGION]?.takeIf { it.isNotEmpty() },
        category = stored[CATEGORY]?.takeIf { it.isNotEmpty() },
        sort = if (stored[SORT] == RecipeSort.TITLE.name) RecipeSort.TITLE else RecipeSort.CATEGORY,
        tags = stored[TAGS].orEmpty(),
        tagMode = if (stored[TAG_MODE] == TagMode.ALL.name) TagMode.ALL else TagMode.ANY,
    )

    private fun writeFilter(stored: MutablePreferences, filter: RecipeFilter) {
        stored[QUERY] = filter.query
        stored[COLLECTION] = filter.collection?.id.orEmpty()
        stored[REGION] = filter.region.orEmpty()
        stored[CATEGORY] = filter.category.orEmpty()
        stored[SORT] = filter.sort.name
        stored[TAGS] = filter.tags
        stored[TAG_MODE] = filter.tagMode.name
    }

    /** The keys of the preferences file. */
    private companion object {
        val COOKING = stringPreferencesKey("cooking_state")
        val QUERY = stringPreferencesKey("filter_query")
        val COLLECTION = stringPreferencesKey("filter_collection")
        val REGION = stringPreferencesKey("filter_region")
        val CATEGORY = stringPreferencesKey("filter_category")
        val SORT = stringPreferencesKey("filter_sort")
        val TAGS = stringSetPreferencesKey("filter_tags")
        val TAG_MODE = stringPreferencesKey("filter_tag_mode")
    }
}
