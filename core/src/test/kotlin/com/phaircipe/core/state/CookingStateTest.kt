package com.phaircipe.core.state

import com.phaircipe.core.TestRecipes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests of [CookingState]: the pure operations on the user's cooking state.
 * Every operation returns a new state and leaves the old one untouched.
 */
class CookingStateTest {
    private val recipe = TestRecipes.byId("a")
    private val empty = CookingState()

    @Test
    fun `a fresh state knows nothing`() {
        assertEquals(emptySet<Int>(), empty.stepsOf("a"))
        assertEquals(emptySet<Int>(), empty.ingredientsOf("a"))
        assertEquals(4, empty.servingsFor(recipe))
        assertNull(empty.daily)
        assertTrue(empty.sidesEnabled)
    }

    @Test
    fun `toggling a step adds and removes it`() {
        val once = empty.withToggledStep(recipe, 0)
        assertEquals(setOf(0), once.stepsOf("a"))
        assertEquals(emptySet<Int>(), once.withToggledStep(recipe, 0).stepsOf("a"))
        assertEquals(emptySet<Int>(), empty.stepsOf("a"))
    }

    @Test
    fun `toggling an ingredient adds and removes it`() {
        val once = empty.withToggledIngredient(recipe, 1)
        assertEquals(setOf(1), once.ingredientsOf("a"))
        assertEquals(emptySet<Int>(), once.withToggledIngredient(recipe, 1).ingredientsOf("a"))
    }

    @Test
    fun `an index outside the recipe is ignored`() {
        assertEquals(empty, empty.withToggledStep(recipe, 5))
        assertEquals(empty, empty.withToggledStep(recipe, -1))
        assertEquals(empty, empty.withToggledIngredient(recipe, 2))
    }

    @Test
    fun `setting the steps drops invalid indices and removes an empty entry`() {
        val state = empty.withSteps(recipe, setOf(0, 9))
        assertEquals(setOf(0), state.stepsOf("a"))
        val cleared = state.withSteps(recipe, emptySet())
        assertFalse(cleared.checkedSteps.containsKey("a"))
    }

    @Test
    fun `setting the ingredients drops invalid indices`() {
        val state = empty.withIngredients(recipe, setOf(0, 1, 7))
        assertEquals(setOf(0, 1), state.ingredientsOf("a"))
    }

    @Test
    fun `the number of servings is limited and can be reset`() {
        val chosen = empty.withServings("a", 8)
        assertEquals(8, chosen.servingsFor(recipe))
        assertEquals(24, empty.withServings("a", 99).servingsFor(recipe))
        // A value below one is a reset, not a choice: the recipe keeps its own number.
        assertEquals(4, empty.withServings("a", -3).servingsFor(recipe))
        val reset = chosen.withServings("a", 0)
        assertEquals(4, reset.servingsFor(recipe))
        assertFalse(reset.servings.containsKey("a"))
    }

    @Test
    fun `a stored number of servings outside the range falls back to the recipe`() {
        val state = empty.copy(servings = mapOf("a" to 99))
        assertEquals(4, state.servingsFor(recipe))
    }

    @Test
    fun `the recipe of the day and the side switch are part of the state`() {
        val state = empty.withDaily(DailyState("2026-12-20", "c")).withSidesEnabled(false)
        assertEquals(DailyState("2026-12-20", "c"), state.daily)
        assertFalse(state.sidesEnabled)
        assertNull(state.withDaily(null).daily)
        assertTrue(empty.sidesEnabled)
    }

    @Test
    fun `the states of two recipes do not touch each other`() {
        val other = TestRecipes.byId("b")
        val state = empty.withToggledStep(recipe, 0).withToggledStep(other, 0)
        assertEquals(setOf(0), state.stepsOf("a"))
        assertEquals(setOf(0), state.stepsOf("b"))
    }
}
