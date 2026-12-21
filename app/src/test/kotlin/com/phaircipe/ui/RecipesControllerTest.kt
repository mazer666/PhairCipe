package com.phaircipe.ui

import com.phaircipe.core.domain.DailyRecipePicker
import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeFilter
import com.phaircipe.core.model.RecipeSort
import com.phaircipe.core.model.TagMode
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Tests of [RecipesController]: what the app does when the user opens a
 * recipe, changes the filter, checks a step or rolls the recipe of the day
 * again. The controller is tested without Android, with the store in memory.
 */
class RecipesControllerTest {

    @Test
    fun `load reads the dataset and stores the recipe of the day`() = runTest {
        val store = FakeStore()
        val controller = controller(store)
        controller.load()
        val daily = store.cooking.first().daily
        assertEquals(DailyRecipePicker.dateKey(TestData.today), daily?.date)
        assertTrue(daily?.recipeId in listOf("stew", "salad"))
    }

    @Test
    fun `load reads the dataset only once`() = runTest {
        val controller = controller(FakeStore())
        val states = controller.uiState(backgroundScope)
        controller.load()
        controller.load()
        assertEquals(3, states.await { !it.loading }.totalCount)
    }

    @Test
    fun `a failure is reported and reload reads the dataset again`() = runTest {
        val controller = controller(FakeStore(), FakeRepository(failures = 1))
        val states = controller.uiState(backgroundScope)
        controller.load()
        assertEquals("broken", states.await { !it.loading }.errorMessage)
        controller.reload()
        assertEquals(3, states.await { it.totalCount > 0 }.totalCount)
    }

    @Test
    fun `opening a recipe remembers the way back`() = runTest {
        val controller = controller(FakeStore())
        val states = controller.uiState(backgroundScope)
        controller.load()
        controller.openRecipe("stew")
        controller.openRecipe("sauce")
        val opened = states.await { it.openRecipe?.id == "sauce" }
        assertEquals("Eintopf", opened.previousRecipeTitle)
        assertTrue(controller.goBack())
        assertEquals("stew", states.await { it.openRecipe?.id == "stew" }.openRecipe?.id)
        assertFalse(controller.goBack())
        val closed = states.await { !it.loading && it.openRecipe == null }
        assertNull(closed.openRecipe)
        assertNull(closed.previousRecipeTitle)
    }

    @Test
    fun `opening the recipe that is already open changes nothing`() = runTest {
        val controller = controller(FakeStore())
        val states = controller.uiState(backgroundScope)
        controller.load()
        controller.openRecipe("stew")
        controller.openRecipe("stew")
        assertNull(states.await { it.openRecipe?.id == "stew" }.previousRecipeTitle)
    }

    @Test
    fun `closing the recipe returns to the list and forgets the way back`() = runTest {
        val controller = controller(FakeStore())
        val states = controller.uiState(backgroundScope)
        controller.load()
        controller.openRecipe("stew")
        controller.openRecipe("sauce")
        controller.closeRecipe()
        val state = states.await { !it.loading && it.openRecipe == null }
        assertNull(state.previousRecipeTitle)
    }

    @Test
    fun `reroll stores another recipe for the same day`() = runTest {
        val store = FakeStore()
        val controller = controller(store)
        controller.load()
        val before = store.cooking.first().daily
        controller.rerollDaily()
        val after = store.cooking.first().daily
        assertNotEquals(before?.recipeId, after?.recipeId)
        assertEquals(DailyRecipePicker.dateKey(TestData.today), after?.date)
    }

    @Test
    fun `checked steps and ingredients are stored`() = runTest {
        val store = FakeStore()
        val controller = controller(store)
        controller.load()
        controller.toggleStep(TestData.stew, 1)
        assertEquals(setOf(1), store.cooking.first().stepsOf("stew"))
        controller.setAllSteps(TestData.stew, true)
        assertEquals(setOf(0, 1), store.cooking.first().stepsOf("stew"))
        controller.setAllSteps(TestData.stew, false)
        assertTrue(store.cooking.first().stepsOf("stew").isEmpty())
        controller.toggleIngredient(TestData.stew, 0)
        assertEquals(setOf(0), store.cooking.first().ingredientsOf("stew"))
        controller.setAllIngredients(TestData.stew, true)
        assertEquals(setOf(0, 1), store.cooking.first().ingredientsOf("stew"))
    }

    @Test
    fun `an index outside the recipe is ignored`() = runTest {
        val store = FakeStore()
        val controller = controller(store)
        controller.load()
        controller.toggleStep(TestData.stew, 7)
        assertTrue(store.cooking.first().stepsOf("stew").isEmpty())
    }

    @Test
    fun `the number of servings is stored and can be removed`() = runTest {
        val store = FakeStore()
        val controller = controller(store)
        controller.load()
        controller.changeServings(TestData.stew, 5)
        assertEquals(5, store.cooking.first().servingsFor(TestData.stew))
        controller.changeServings(TestData.stew, 0)
        assertEquals(2, store.cooking.first().servingsFor(TestData.stew))
    }

    @Test
    fun `the visible list follows the stored query`() = runTest {
        val controller = controller(FakeStore())
        val states = controller.uiState(backgroundScope)
        controller.load()
        controller.setQuery("salat")
        assertEquals(listOf("salad"), states.await { it.visible.isNotEmpty() }.visible.map { it.id })
    }

    @Test
    fun `selecting a collection resets region and category`() = runTest {
        val store = FakeStore(
            filter = RecipeFilter(collection = RecipeCollection.EUROPA, region = "Italien", category = "Salat"),
        )
        val controller = controller(store)
        controller.load()
        controller.selectCollection(RecipeCollection.KLASSIKER)
        val filter = store.filter.first()
        assertEquals(RecipeCollection.KLASSIKER, filter.collection)
        assertNull(filter.region)
        assertNull(filter.category)
    }

    @Test
    fun `a tag is added, removed and combined`() = runTest {
        val store = FakeStore()
        val controller = controller(store)
        controller.load()
        controller.toggleTag("vegetarisch")
        controller.toggleTag("schnell")
        assertEquals(setOf("vegetarisch", "schnell"), store.filter.first().tags)
        controller.setTagMode(TagMode.ALL)
        assertEquals(TagMode.ALL, store.filter.first().tagMode)
        controller.toggleTag("schnell")
        assertEquals(setOf("vegetarisch"), store.filter.first().tags)
    }

    @Test
    fun `resetFilter stores the empty filter`() = runTest {
        val store = FakeStore(filter = RecipeFilter(query = "salat", tags = setOf("vegetarisch")))
        val controller = controller(store)
        controller.load()
        controller.resetFilter()
        assertTrue(store.filter.first().isEmpty)
    }

    @Test
    fun `resetFilter keeps the sort order and the tag mode`() = runTest {
        val store = FakeStore(
            filter = RecipeFilter(
                query = "salat",
                tags = setOf("vegetarisch"),
                sort = RecipeSort.TITLE,
                tagMode = TagMode.ALL,
            ),
        )
        val controller = controller(store)
        controller.load()
        controller.resetFilter()
        val filter = store.filter.first()
        assertTrue(filter.isEmpty)
        assertEquals(RecipeSort.TITLE, filter.sort)
        assertEquals(TagMode.ALL, filter.tagMode)
    }

    @Test
    fun `two tag changes that overlap do not lose one`() = runTest {
        val store = FakeStore(readDelayMillis = 50)
        val controller = controller(store)
        controller.load()
        val first = async { controller.toggleTag("vegetarisch") }
        val second = async { controller.toggleTag("schnell") }
        first.await()
        second.await()
        assertEquals(setOf("vegetarisch", "schnell"), store.filter.first().tags)
    }

    private fun TestScope.controller(
        store: FakeStore,
        repository: FakeRepository = FakeRepository(),
    ): RecipesController = RecipesController(repository, store, Random(7), { TestData.today })

    /**
     * The first state that satisfies [predicate].
     *
     * WHY a predicate and not `value`: the state is derived and shared while a
     * screen collects it, so a read right after a change can still see the
     * value of a moment ago. A predicate that the old value does not satisfy
     * waits for the state the change leads to — which is what a screen does.
     */
    private suspend fun StateFlow<RecipesUiState>.await(
        predicate: (RecipesUiState) -> Boolean,
    ): RecipesUiState = first(predicate)
}
