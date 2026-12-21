package com.phaircipe.core.domain

import com.phaircipe.core.TestRecipes
import com.phaircipe.core.state.DailyState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.util.Locale
import kotlin.random.Random

/**
 * Tests of [DailyRecipePicker].
 *
 * The expected indices are the output of the TypeScript original of
 * Discophery (parity check, 2026-12-20): the hash and its prefix are the same,
 * so both apps suggest the same recipe on the same day.
 */
class DailyRecipePickerTest {
    private val recipes = TestRecipes.fixture()
    private val today = LocalDate.of(2026, 12, 20)

    @Test
    fun `the index of the day is the hash of the date`() {
        assertEquals(79, DailyRecipePicker.dailyIndex("2026-12-20", 100))
        assertEquals(60, DailyRecipePicker.dailyIndex("2026-12-21", 100))
        assertEquals(92, DailyRecipePicker.dailyIndex("2024-01-01", 100))
        assertEquals(1, DailyRecipePicker.dailyIndex("1970-01-01", 7))
        assertEquals(3, DailyRecipePicker.dailyIndex("2026-12-20", 4))
        assertEquals(0, DailyRecipePicker.dailyIndex("2026-12-20", 0))
    }

    @Test
    fun `the date key is the local date`() {
        assertEquals("2026-12-20", DailyRecipePicker.dateKey(today))
        assertEquals("2024-01-05", DailyRecipePicker.dateKey(LocalDate.of(2024, 1, 5)))
    }

    @Test
    fun `the date key does not depend on the locale of the device`() {
        val previous = Locale.getDefault()
        try {
            // A locale with its own digits would turn the key into another
            // string, and the app would suggest another recipe than the web app.
            Locale.setDefault(Locale.forLanguageTag("ar-EG"))
            assertEquals("2026-12-20", DailyRecipePicker.dateKey(today))
            assertEquals(79, DailyRecipePicker.dailyIndex(DailyRecipePicker.dateKey(today), 100))
        } finally {
            Locale.setDefault(previous)
        }
    }

    @Test
    fun `desserts and accessories are not suggested`() {
        assertEquals(
            listOf("a", "c", "e", "f"),
            DailyRecipePicker.dailyCandidates(recipes).map { it.id },
        )
    }

    @Test
    fun `a list of desserts only is suggested as it is`() {
        val desserts = listOf(TestRecipes.byId("b"))
        assertEquals(desserts, DailyRecipePicker.dailyCandidates(desserts))
    }

    @Test
    fun `the same date gives the same recipe`() {
        val first = DailyRecipePicker.resolve(recipes, null, today)!!
        val second = DailyRecipePicker.resolve(recipes, null, today)!!
        assertEquals("f", first.recipe.id)
        assertEquals(first.recipe.id, second.recipe.id)
        assertEquals(DailyState("2026-12-20", "f"), first.state)
    }

    @Test
    fun `the stored recipe of today is kept`() {
        val pick = DailyRecipePicker.resolve(recipes, DailyState("2026-12-20", "c"), today)!!
        assertEquals("c", pick.recipe.id)
        assertEquals(DailyState("2026-12-20", "c"), pick.state)
    }

    @Test
    fun `a stored recipe of another day is ignored`() {
        val pick = DailyRecipePicker.resolve(recipes, DailyState("2026-12-19", "c"), today)!!
        assertEquals("f", pick.recipe.id)
    }

    @Test
    fun `a stored recipe that left the pool is replaced`() {
        val pick = DailyRecipePicker.resolve(recipes, DailyState("2026-12-20", "b"), today)!!
        assertEquals("f", pick.recipe.id)
    }

    @Test
    fun `the pick of an empty list is null`() {
        assertNull(DailyRecipePicker.resolve(emptyList(), null, today))
        assertNull(DailyRecipePicker.reroll(emptyList(), null, today, Random(1)))
    }

    @Test
    fun `rerolling never returns the current recipe`() {
        val random = Random(7)
        val current = TestRecipes.byId("a")
        repeat(500) {
            val pick = DailyRecipePicker.reroll(recipes, current, today, random)!!
            assertNotEquals(current.id, pick.recipe.id)
            assertEquals("2026-12-20", pick.state.date)
            assertEquals(pick.recipe.id, pick.state.recipeId)
        }
    }

    @Test
    fun `rerolling a single candidate returns it`() {
        val only = listOf(TestRecipes.byId("a"))
        val pick = DailyRecipePicker.reroll(only, only.first(), today, Random(3))!!
        assertEquals("a", pick.recipe.id)
    }
}
