package com.phaircipe.core.domain

import com.phaircipe.core.TestRecipes
import com.phaircipe.core.model.Recipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

/**
 * Tests of [AmountFormatter].
 *
 * The expected strings are the output of the TypeScript original of
 * Discophery on the same inputs (parity check, 2026-12-20).
 */
class AmountFormatterTest {
    @Test
    fun `counts are shown with kitchen fractions`() {
        val values = listOf(
            0.25, 0.5, 1.5, 2.3333, 0.3333, 9.6, 10.0, 12.4, 0.125, 0.75, 0.6667, 3.04, 0.04, 1.05, 0.0,
        )
        val expected = listOf(
            "¼", "½", "1½", "2⅓", "⅓", "9.6", "10", "12", "⅛", "¾", "⅔", "3", "0", "1.1", "0",
        )
        assertEquals(expected, values.map { AmountFormatter.formatCount(it) })
    }

    @Test
    fun `weights and volumes are rounded for their unit`() {
        val inputs = listOf(
            250.0 to "g", 12.5 to "g", 0.75 to "l", 1.25 to "kg", 9.96 to "ml", 1.5 to "",
            0.5 to "Stück", 2.0 to "EL", 0.0 to "g", -1.0 to "g", 1234.6 to "g", 0.125 to "cm",
            1.005 to "kg", 3.5 to "L",
        )
        val expected = listOf(
            "250", "13", "0.75", "1.3", "10", "1½", "½", "2", "", "", "1235", "0.13", "1", "3½",
        )
        assertEquals(expected, inputs.map { (value, unit) -> AmountFormatter.formatAmount(value, unit) })
    }

    @Test
    fun `a quantity that is not positive or not finite is empty`() {
        assertEquals("", AmountFormatter.formatAmount(0.0, "g"))
        assertEquals("", AmountFormatter.formatAmount(-2.0, "Stück"))
        assertEquals("", AmountFormatter.formatAmount(Double.NaN, "g"))
        assertEquals("", AmountFormatter.formatAmount(Double.POSITIVE_INFINITY, "g"))
    }

    @Test
    fun `scaling keeps a missing quantity missing`() {
        assertNull(AmountFormatter.scaleAmount(null, 2.0))
        assertEquals(1.0, AmountFormatter.scaleAmount(2.0, 0.5)!!, 0.0)
    }

    @Test
    fun `the ingredient text carries the scaled quantity and the unit`() {
        assertEquals(
            "600 g Hähnchenbrust",
            AmountFormatter.ingredientText(TestRecipes.ingredient(400.0, "g", "Hähnchenbrust"), 1.5),
        )
        assertEquals(
            "1 Stück Zwiebeln",
            AmountFormatter.ingredientText(TestRecipes.ingredient(2.0, "Stück", "Zwiebeln"), 0.5),
        )
        assertEquals(
            "Erdnüsse",
            AmountFormatter.ingredientText(TestRecipes.ingredient(null, "", "Erdnüsse"), 2.0),
        )
        assertEquals(
            "½ Ei",
            AmountFormatter.ingredientText(TestRecipes.ingredient(0.5, "", "Ei"), 1.0),
        )
    }

    @Test
    fun `the amount column is empty without a quantity and omits an empty unit`() {
        assertEquals("", AmountFormatter.amountColumn(TestRecipes.ingredient(null, "g", "Salz"), 1.0))
        assertEquals("2 EL", AmountFormatter.amountColumn(TestRecipes.ingredient(2.0, "EL", "Öl"), 1.0))
        assertEquals("3", AmountFormatter.amountColumn(TestRecipes.ingredient(1.5, "", "Eier"), 2.0))
    }

    @Test
    fun `the factor is the chosen servings over the recipe's own`() {
        val recipe = TestRecipes.byId("a")
        assertEquals(1.5, AmountFormatter.servingsFactor(recipe, 6), 0.0)
        assertEquals(0.5, AmountFormatter.servingsFactor(recipe, 2), 0.0)
    }

    @Test
    fun `a recipe without servings falls back to one`() {
        val recipe: Recipe = TestRecipes.byId("a").copy(servings = 0)
        assertEquals(3.0, AmountFormatter.servingsFactor(recipe, 3), 0.0)
    }

    @Test
    fun `the decimal point does not follow the device locale`() {
        // A German device must not turn 1.6 into "1,6": the dataset uses a point.
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            assertEquals("1.6", AmountFormatter.formatCount(1.6))
            assertEquals("0.75", AmountFormatter.formatAmount(0.75, "l"))
        } finally {
            Locale.setDefault(previous)
        }
    }
}
