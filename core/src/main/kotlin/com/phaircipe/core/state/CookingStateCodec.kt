package com.phaircipe.core.state

import com.phaircipe.core.domain.AmountFormatter
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Turns the cooking state into the text that is stored, and back.
 *
 * The stored text is JSON. Decoding is tolerant: a file that was written by an
 * older version, or that is damaged, must never keep the app from starting. A
 * value that cannot be read is dropped, the rest of the state is kept.
 *
 * Usage: `val state = CookingStateCodec.decode(text)`.
 */
object CookingStateCodec {
    private val json = Json { ignoreUnknownKeys = true }

    /** The stored form of [DailyState]. */
    @Serializable
    private data class StoredDaily(val date: String, val recipeId: String)

    /** The stored form of [CookingState]; every field has a default, so an older file still reads. */
    @Serializable
    private data class StoredState(
        val steps: Map<String, List<Int>> = emptyMap(),
        val ingredients: Map<String, List<Int>> = emptyMap(),
        val servings: Map<String, Int> = emptyMap(),
        val daily: StoredDaily? = null,
        val sidesEnabled: Boolean = true,
    )

    /** The stored text of [state]. */
    fun encode(state: CookingState): String {
        val stored = StoredState(
            steps = state.checkedSteps.mapValues { it.value.sorted() },
            ingredients = state.checkedIngredients.mapValues { it.value.sorted() },
            servings = state.servings,
            daily = state.daily?.let { StoredDaily(it.date, it.recipeId) },
            sidesEnabled = state.sidesEnabled,
        )
        return json.encodeToString(stored)
    }

    /** The state in [text], or null when the text cannot be read at all. */
    fun decodeOrNull(text: String): CookingState? {
        val stored = try {
            json.decodeFromString<StoredState>(text)
        } catch (error: SerializationException) {
            return null
        } catch (error: IllegalArgumentException) {
            return null
        }
        return CookingState(
            checkedSteps = stored.steps.mapValues { entry -> entry.value.filterTo(mutableSetOf()) { it >= 0 } },
            checkedIngredients = stored.ingredients.mapValues { entry -> entry.value.filterTo(mutableSetOf()) { it >= 0 } },
            servings = stored.servings.filterValues { it in 1..AmountFormatter.MAX_SERVINGS },
            daily = stored.daily?.let { DailyState(it.date, it.recipeId) },
            sidesEnabled = stored.sidesEnabled,
        )
    }

    /** The state in [text]; the empty state when the text cannot be read. */
    fun decode(text: String): CookingState = decodeOrNull(text) ?: CookingState()
}
