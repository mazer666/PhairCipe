package com.phaircipe.core.domain

import com.phaircipe.core.TestRecipes
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests of [RecipeSearchIndex]: what a recipe is searched by, and how the
 * query is compared.
 */
class RecipeSearchIndexTest {
    private val recipes = TestRecipes.fixture()
    private val index = RecipeSearchIndex(recipes)

    @Test
    fun `an empty query matches every recipe`() {
        for (recipe in recipes) {
            assertTrue(recipe.id, index.matches(recipe.id, ""))
            assertTrue(recipe.id, index.matches(recipe.id, "   "))
        }
    }

    @Test
    fun `the title, the region, the category and the collection are searched`() {
        assertTrue(index.matches("a", "geschnetzeltes"))
        assertTrue(index.matches("a", "schweiz"))
        assertTrue(index.matches("a", "europa"))
        assertTrue(index.matches("e", "nordamerika"))
    }

    @Test
    fun `the tag names and the ingredient names are searched`() {
        assertTrue(index.matches("a", "huhn"))
        assertTrue(index.matches("a", "zwiebeln"))
        assertTrue(index.matches("c", "erdnusse"))
        assertFalse(index.matches("b", "zwiebeln"))
    }

    @Test
    fun `the query ignores case, umlauts and the sharp s`() {
        assertTrue(index.matches("a", "ZÜRCHER"))
        assertTrue(index.matches("b", "osterreich"))
        assertTrue(index.matches("f", "arger"))
    }

    @Test
    fun `an unknown recipe matches nothing`() {
        assertFalse(index.matches("missing", "mehl"))
    }

    @Test
    fun `the haystack of a recipe contains the searchable fields`() {
        val haystack = RecipeSearchIndex.haystackOf(TestRecipes.byId("a"))
        assertTrue(haystack.contains("zurcher geschnetzeltes"))
        assertTrue(haystack.contains("hahnchenbrust"))
        assertTrue(haystack.contains("pfanne"))
    }
}
