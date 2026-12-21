package com.phaircipe.core.domain

import com.phaircipe.core.model.Recipe
import com.phaircipe.core.state.DailyState
import java.time.LocalDate
import java.util.Locale
import kotlin.random.Random

/**
 * The recipe of the day together with the state that has to be stored for it.
 *
 * Usage: `val pick = DailyRecipePicker.resolve(recipes, state.daily, today)`.
 */
data class DailyPick(val recipe: Recipe, val state: DailyState)

/**
 * Chooses the recipe of the day.
 *
 * The choice is deterministic: the same date and the same candidate pool always
 * give the same recipe, so the suggestion does not change while the app is
 * open and does not depend on a server. The hash and its prefix are the ones of
 * the Discophery web app, so both apps suggest the same recipe on the same day
 * as long as the dataset is the same.
 *
 * Usage: `DailyRecipePicker.resolve(recipes, stored, LocalDate.now())`.
 */
object DailyRecipePicker {
    /**
     * The prefix of the hashed text. It names the origin of the rule, not the
     * product: changing it would give every day a different recipe than the
     * web app shows.
     */
    private const val HASH_PREFIX = "discophery-"

    /** The 32-bit FNV-1a offset basis as a signed integer. */
    private const val FNV_OFFSET_BASIS = -0x7ee3623b

    /** The 32-bit FNV-1a prime; the multiplication wraps, as in the original. */
    private const val FNV_PRIME = 16777619

    /**
     * The date key in the form JJJJ-MM-TT, in the local time zone of the device.
     *
     * The format uses [Locale.ROOT] on purpose: a locale with its own digits
     * (Arabic, for example) would otherwise turn the key into another string,
     * and the app would suggest a different recipe than the web app.
     */
    fun dateKey(date: LocalDate): String =
        String.format(Locale.ROOT, "%04d-%02d-%02d", date.year, date.monthValue, date.dayOfMonth)

    /**
     * The index of the recipe of the day: the unsigned 32-bit FNV-1a hash of
     * the prefixed date key, modulo the size of the pool.
     */
    fun dailyIndex(key: String, total: Int): Int {
        if (total <= 0) return 0
        val hash = fnv1a32(HASH_PREFIX + key).toLong() and 0xFFFFFFFFL
        return (hash % total).toInt()
    }

    /**
     * The recipes that can be suggested: a dessert or an accessory (a side
     * dish, a sauce, a salad) is not a meal. When the dataset consists of such
     * recipes only, the whole list is used.
     */
    fun dailyCandidates(recipes: List<Recipe>): List<Recipe> {
        val meals = recipes.filter { recipe ->
            "dessert" !in recipe.tags && "zubehör" !in recipe.tags
        }
        return meals.ifEmpty { recipes }
    }

    /**
     * The recipe of the day: the stored choice of today when it is still in
     * the pool, otherwise the deterministic pick. Null for an empty list.
     *
     * The returned [DailyPick.state] is what the caller stores, so that a later
     * change of the dataset cannot move today's suggestion.
     */
    fun resolve(recipes: List<Recipe>, stored: DailyState?, today: LocalDate): DailyPick? {
        if (recipes.isEmpty()) return null
        val key = dateKey(today)
        val pool = dailyCandidates(recipes)
        val storedPick = stored
            ?.takeIf { it.date == key }
            ?.let { state -> pool.firstOrNull { it.id == state.recipeId } }
        if (storedPick != null) return DailyPick(storedPick, DailyState(key, storedPick.id))
        val recipe = pool[dailyIndex(key, pool.size)]
        return DailyPick(recipe, DailyState(key, recipe.id))
    }

    /**
     * A different recipe for today. The current recipe is not drawn again
     * while the pool has more than one entry; after twenty attempts the draw
     * is accepted as it is, so that the function always terminates.
     */
    fun reroll(
        recipes: List<Recipe>,
        current: Recipe?,
        today: LocalDate,
        random: Random,
    ): DailyPick? {
        if (recipes.isEmpty()) return null
        val pool = dailyCandidates(recipes)
        var pick = pool[random.nextInt(pool.size)]
        if (pool.size > 1) {
            var attempts = 0
            while (current != null && pick.id == current.id && attempts < 20) {
                pick = pool[random.nextInt(pool.size)]
                attempts += 1
            }
        }
        return DailyPick(pick, DailyState(dateKey(today), pick.id))
    }

    /** The 32-bit FNV-1a hash of [text]; the overflow of the product wraps. */
    private fun fnv1a32(text: String): Int {
        var hash = FNV_OFFSET_BASIS
        for (char in text) {
            hash = hash xor char.code
            hash *= FNV_PRIME
        }
        return hash
    }
}
