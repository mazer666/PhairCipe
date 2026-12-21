package com.phaircipe.core.domain

import com.phaircipe.core.TestRecipes
import com.phaircipe.core.model.RecipeSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Tests of [Sides]: the side entries of a recipe and the links between the
 * dishes and the accessories that belong to them.
 */
class SidesTest {
    private val recipes = TestRecipes.fixture()
    private val main = TestRecipes.byId("a").copy(
        sides = listOf(RecipeSide("Dazu passt", listOf("Sauce Bolognese", "Grüner Salat"))),
    )

    @Test
    fun `the side entries of a recipe are flattened in order`() {
        assertEquals(listOf("Sauce Bolognese", "Grüner Salat"), Sides.sideItems(main))
        assertEquals(emptyList<String>(), Sides.sideItems(TestRecipes.byId("b")))
        assertEquals(emptyList<RecipeSide>(), Sides.sidesOf(TestRecipes.byId("b")))
    }

    @Test
    fun `only accessories are linked, by their title`() {
        val accessories = Sides.accessoryByTitle(recipes)
        assertEquals(setOf("sauce bolognese"), accessories.keys)
        assertEquals("d", Sides.accessoryFor("Sauce Bolognese", accessories)?.id)
        assertEquals("d", Sides.accessoryFor("  sauce bolognese  ", accessories)?.id)
        assertNull(Sides.accessoryFor("Grüner Salat", accessories))
        assertNull(Sides.accessoryFor("", accessories))
    }

    @Test
    fun `the first accessory of a title wins`() {
        val second = TestRecipes.byId("d").copy(id = "d2")
        val accessories = Sides.accessoryByTitle(listOf(TestRecipes.byId("d"), second))
        assertEquals("d", accessories["sauce bolognese"]?.id)
    }

    @Test
    fun `used in lists the dishes that name the recipe as a side`() {
        val list = listOf(main, TestRecipes.byId("d"), TestRecipes.byId("b"))
        assertEquals(listOf("a"), Sides.usedIn(TestRecipes.byId("d"), list).map { it.id })
        assertEquals(emptyList<String>(), Sides.usedIn(TestRecipes.byId("b"), list).map { it.id })
        assertEquals(emptyList<String>(), Sides.usedIn(TestRecipes.byId("a"), list).map { it.id })
    }
}
