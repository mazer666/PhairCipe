package com.phaircipe.ui

import com.phaircipe.core.domain.DailyRecipePicker
import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeFilter
import com.phaircipe.core.model.RecipeSort
import com.phaircipe.core.state.CookingState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests of [RecipesUiState.of]: the state a screen shows is derived from the
 * dataset, the stored state, the stored filter and the navigation.
 */
class RecipesUiStateTest {

    @Test
    fun `the visible list follows the stored filter`() {
        val state = state(filter = RecipeFilter(query = "sauce"))
        assertEquals(listOf("sauce"), state.visible.map { it.id })
        assertEquals(3, state.totalCount)
        assertFalse(state.loading)
        assertNull(state.errorMessage)
    }

    @Test
    fun `the list is sorted by title when the filter says so`() {
        val state = state(filter = RecipeFilter(sort = RecipeSort.TITLE))
        assertEquals(listOf("Eintopf", "Salat", "Sauce"), state.visible.map { it.title })
    }

    @Test
    fun `a stored category that the selection no longer offers is dropped`() {
        val filter = RecipeFilter(collection = RecipeCollection.EUROPA, category = "Sauce")
        val state = state(filter = filter)
        assertNull(state.filter.category)
        assertEquals(listOf("stew", "salad"), state.visible.map { it.id })
    }

    @Test
    fun `a stored region that the selection no longer offers is dropped`() {
        val filter = RecipeFilter(collection = RecipeCollection.EUROPA, region = "Frankreich")
        val state = state(filter = filter)
        assertNull(state.filter.region)
        assertEquals(listOf("stew", "salad"), state.visible.map { it.id })
    }

    @Test
    fun `a stored tag that the vocabulary does not know is dropped`() {
        val filter = RecipeFilter(tags = setOf("vegetarisch", "unbekannt"))
        val state = state(filter = filter)
        assertEquals(setOf("vegetarisch"), state.filter.tags)
        assertEquals(listOf("salad"), state.visible.map { it.id })
    }

    @Test
    fun `every recipe can be found by its id`() {
        assertEquals(setOf("sauce", "stew", "salad"), state().recipesById.keys)
    }

    @Test
    fun `the regions and categories belong to the selected collection`() {
        val state = state(filter = RecipeFilter(collection = RecipeCollection.EUROPA))
        assertEquals(listOf("Deutschland", "Italien"), state.regions)
        assertEquals(listOf("Eintopf", "Salat"), state.categories)
    }

    @Test
    fun `the accessory recipes and the recipes that use the open recipe are derived`() {
        val state = state(navigation = NavigationState(openId = "sauce"))
        assertEquals("sauce", state.accessoryRecipes["sauce"]?.id)
        assertEquals(listOf("stew"), state.usedIn.map { it.id })
        assertEquals("sauce", state.openRecipe?.id)
    }

    @Test
    fun `a recipe without a side has nothing that uses it`() {
        val state = state(navigation = NavigationState(openId = "stew"))
        assertTrue(state.usedIn.isEmpty())
    }

    @Test
    fun `the title of the recipe the user came from is kept`() {
        val state = state(navigation = NavigationState(openId = "salad", history = listOf("stew")))
        assertEquals("Eintopf", state.previousRecipeTitle)
    }

    @Test
    fun `the recipe of the day is the one the picker resolves`() {
        val state = state()
        val expected = DailyRecipePicker.resolve(TestData.data.recipes, null, TestData.today)?.recipe
        assertEquals(expected?.id, state.daily?.id)
    }

    @Test
    fun `a stored recipe of the day wins over the deterministic pick`() {
        val cooking = CookingState(daily = com.phaircipe.core.state.DailyState("2026-02-03", "salad"))
        val state = state(cooking = cooking)
        assertEquals("salad", state.daily?.id)
    }

    @Test
    fun `loading and failure are reported as they are`() {
        val loading = RecipesUiState.of(
            load = RecipesLoadState.Loading,
            cooking = CookingState(),
            filter = RecipeFilter(),
            navigation = NavigationState(),
            today = TestData.today,
        )
        assertTrue(loading.loading)
        assertNull(loading.errorMessage)

        val failed = RecipesUiState.of(
            load = RecipesLoadState.Failed("broken"),
            cooking = CookingState(),
            filter = RecipeFilter(),
            navigation = NavigationState(),
            today = TestData.today,
        )
        assertFalse(failed.loading)
        assertEquals("broken", failed.errorMessage)
        assertTrue(failed.visible.isEmpty())
    }

    private fun state(
        load: RecipesLoadState = TestData.loaded(),
        cooking: CookingState = CookingState(),
        filter: RecipeFilter = RecipeFilter(),
        navigation: NavigationState = NavigationState(),
    ): RecipesUiState = RecipesUiState.of(load, cooking, filter, navigation, TestData.today)
}
