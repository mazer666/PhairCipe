package com.phaircipe.core.domain

import com.phaircipe.core.TestRecipes
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Tests of [ProgressTracker]: the rules behind the checkable ingredients and
 * steps, including the indices that no longer belong to a recipe.
 */
class ProgressTrackerTest {
    private val recipe = TestRecipes.byId("a")

    @Test
    fun `the step progress counts only indices of the recipe`() {
        assertEquals(Progress(0, 1), ProgressTracker.stepProgress(recipe, emptySet()))
        assertEquals(Progress(1, 1), ProgressTracker.stepProgress(recipe, setOf(0)))
        assertEquals(Progress(0, 1), ProgressTracker.stepProgress(recipe, setOf(7)))
        assertEquals(Progress(0, 1), ProgressTracker.stepProgress(recipe, setOf(-1)))
    }

    @Test
    fun `the ingredient progress counts only indices of the recipe`() {
        assertEquals(Progress(0, 2), ProgressTracker.ingredientProgress(recipe, emptySet()))
        assertEquals(Progress(2, 2), ProgressTracker.ingredientProgress(recipe, setOf(0, 1)))
        assertEquals(Progress(1, 2), ProgressTracker.ingredientProgress(recipe, setOf(1, 9)))
    }

    @Test
    fun `toggling adds and removes an index`() {
        val once = ProgressTracker.toggle(emptySet(), 1, 2)
        assertEquals(setOf(1), once)
        assertEquals(emptySet<Int>(), ProgressTracker.toggle(once, 1, 2))
    }

    @Test
    fun `toggling ignores an index outside the recipe`() {
        val current = setOf(0)
        assertEquals(current, ProgressTracker.toggle(current, 2, 2))
        assertEquals(current, ProgressTracker.toggle(current, -1, 2))
        assertEquals(emptySet<Int>(), ProgressTracker.toggle(emptySet(), 5, 0))
    }

    @Test
    fun `all indices of a list are every index from zero`() {
        assertEquals(setOf(0, 1, 2), ProgressTracker.all(3))
        assertEquals(emptySet<Int>(), ProgressTracker.all(0))
    }

    @Test
    fun `the recipes in progress are those with at least one valid checked step`() {
        val recipes = TestRecipes.fixture()
        val checked = mapOf("a" to setOf(0), "b" to setOf(4), "c" to emptySet())
        assertEquals(1, ProgressTracker.countRecipesInProgress(recipes, checked))
        assertEquals(0, ProgressTracker.countRecipesInProgress(recipes, emptyMap()))
        assertEquals(0, ProgressTracker.countRecipesInProgress(emptyList(), checked))
    }
}
