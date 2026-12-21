package com.phaircipe.core.domain

import com.phaircipe.core.TestRecipes
import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeFilter
import com.phaircipe.core.model.RecipeSort
import com.phaircipe.core.model.TagMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests of [RecipeQuery].
 *
 * The expected results are the output of the TypeScript original of
 * Discophery on the same fixture (parity check, 2026-12-20).
 */
class RecipeQueryTest {
    private val recipes = TestRecipes.fixture()
    private val index = RecipeSearchIndex(recipes)
    private val all = RecipeFilter()

    private fun ids(filter: RecipeFilter): List<String> =
        RecipeQuery.filterRecipes(recipes, filter, index).map { it.id }

    @Test
    fun `an empty filter does not restrict the list`() {
        assertTrue(all.isEmpty)
        assertEquals(listOf("a", "b", "c", "d", "e", "f"), ids(all))
    }

    @Test
    fun `the search finds recipes by ingredient, collection, category and tag`() {
        assertEquals(listOf("a"), ids(all.copy(query = "zwiebel")))
        assertEquals(listOf("a", "b", "d"), ids(all.copy(query = "europa")))
        assertEquals(listOf("b"), ids(all.copy(query = "osterreich")))
        assertEquals(listOf("a"), ids(all.copy(query = "huhn")))
        assertEquals(listOf("e"), ids(all.copy(query = "burger")))
        assertEquals(listOf("c"), ids(all.copy(query = "erdnusse")))
        assertEquals(listOf("a"), ids(all.copy(query = "ZÜRCHER")))
        assertEquals(listOf("a", "b", "c", "d", "e", "f"), ids(all.copy(query = "  ")))
    }

    @Test
    fun `tags work together as any or as all`() {
        val tags = setOf("dessert", "sauce")
        assertEquals(listOf("b", "d"), ids(all.copy(tags = tags, tagMode = TagMode.ANY)))
        assertEquals(emptyList<String>(), ids(all.copy(tags = tags, tagMode = TagMode.ALL)))
        assertEquals(listOf("a", "b", "c", "d", "e", "f"), ids(all.copy(tags = emptySet())))
    }

    @Test
    fun `collection, region and category restrict the list`() {
        assertEquals(listOf("a", "b", "d"), ids(all.copy(collection = RecipeCollection.EUROPA)))
        assertEquals(
            listOf("c"),
            ids(
                all.copy(
                    collection = RecipeCollection.ASIEN,
                    region = "Asien",
                    category = "Thailand",
                ),
            ),
        )
        assertEquals(listOf("a"), ids(all.copy(category = "Schweiz")))
    }

    @Test
    fun `the tag counts ignore the tag selection itself`() {
        val counts = RecipeQuery.countTags(recipes, all, index)
        assertEquals(RecipeVocabulary.TAG_ORDER.size, counts.size)
        assertEquals(1, counts["dessert"])
        assertEquals(1, counts["zubehör"])
        assertEquals(1, counts["sauce"])
        assertEquals(1, counts["backen"])
        assertEquals(1, counts["pfanne"])
        assertEquals(1, counts["huhn"])
        assertEquals(1, counts["schnell"])
        assertEquals(1, counts["sandwich"])
        assertEquals(0, counts["vegan"])
        assertEquals(0, counts["mikrowelle"])
    }

    @Test
    fun `the tag counts follow the query and the collection`() {
        val counts = RecipeQuery.countTags(recipes, all.copy(query = "mehl"), index)
        assertEquals(1, counts["dessert"])
        assertEquals(1, counts["backen"])
        assertEquals(0, counts["zubehör"])
        assertEquals(0, counts["sauce"])
    }

    @Test
    fun `a tag the vocabulary does not know is counted too`() {
        val extended = recipes + TestRecipes.byId("a").copy(id = "g", tags = listOf("neu"))
        val counts = RecipeQuery.countTags(extended, all, RecipeSearchIndex(extended))
        assertEquals(1, counts["neu"])
    }

    @Test
    fun `sorting by title uses the German collation`() {
        assertEquals(
            listOf("b", "f", "e", "c", "d", "a"),
            RecipeQuery.sortRecipes(recipes, RecipeSort.TITLE).map { it.id },
        )
    }

    @Test
    fun `sorting by category groups by collection, region, category and title`() {
        assertEquals(
            listOf("f", "d", "b", "a", "c", "e"),
            RecipeQuery.sortRecipes(recipes, RecipeSort.CATEGORY).map { it.id },
        )
    }

    @Test
    fun `sorting leaves the input list untouched`() {
        val before = recipes.map { it.id }
        RecipeQuery.sortRecipes(recipes, RecipeSort.TITLE)
        assertEquals(before, recipes.map { it.id })
    }

    @Test
    fun `regions and categories are listed alphabetically`() {
        assertEquals(
            listOf("Asien", "Einzelrezepte", "Europa", "Nordamerika"),
            RecipeQuery.regionsFor(recipes, null),
        )
        assertEquals(listOf("Europa"), RecipeQuery.regionsFor(recipes, RecipeCollection.EUROPA))
        assertEquals(
            listOf("Italien", "Österreich & Deutschland", "Schweiz"),
            RecipeQuery.categoriesFor(recipes, RecipeCollection.EUROPA, "Europa"),
        )
        assertEquals(
            listOf("Burger", "Italien", "Österreich & Deutschland", "Schweiz", "Thailand"),
            RecipeQuery.categoriesFor(recipes, null, null),
        )
    }

    @Test
    fun `the description of a card is the region and the category`() {
        assertEquals(
            listOf(
                "Europa · Schweiz",
                "Europa · Österreich & Deutschland",
                "Asien · Thailand",
                "Europa · Italien",
                "Nordamerika · Burger",
                "Einzelrezepte",
            ),
            recipes.map { RecipeQuery.describe(it) },
        )
    }
}
