package com.phaircipe.core.domain

import com.phaircipe.core.TestRecipes
import com.phaircipe.core.model.Ingredient
import com.phaircipe.core.model.Recipe
import com.phaircipe.core.model.RecipeStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Tests of [StepAnnotator]: which mention of an ingredient carries the scaled
 * quantity, and how often.
 */
class StepAnnotatorTest {
    private fun recipe(ingredients: List<Ingredient>, steps: List<String>): Recipe =
        TestRecipes.byId("a").copy(
            ingredients = ingredients,
            steps = steps.map { RecipeStep(it) },
        )

    @Test
    fun `the first mention of an ingredient carries its scaled quantity`() {
        val subject = recipe(
            listOf(
                TestRecipes.ingredient(2.0, "Stück", "Zwiebeln"),
                TestRecipes.ingredient(400.0, "g", "Hähnchenbrust"),
            ),
            listOf("Zwiebeln anbraten, Hähnchenbrust zugeben."),
        )
        assertEquals(
            listOf(
                StepSegment("Zwiebeln", highlighted = true, amount = "2 Stück"),
                StepSegment(" anbraten, ", highlighted = false),
                StepSegment("Hähnchenbrust", highlighted = true, amount = "400 g"),
                StepSegment(" zugeben.", highlighted = false),
            ),
            StepAnnotator.annotateSteps(subject, servings = 4).single(),
        )
    }

    @Test
    fun `an ingredient is annotated once in the whole recipe`() {
        val subject = recipe(
            listOf(TestRecipes.ingredient(2.0, "Stück", "Zwiebeln")),
            listOf("Zwiebeln anbraten.", "Nochmals Zwiebeln erwähnen."),
        )
        val steps = StepAnnotator.annotateSteps(subject, servings = 4)
        assertEquals("2 Stück", steps[0].first { it.highlighted }.amount)
        assertNull(steps[1].first { it.highlighted }.amount)
    }

    @Test
    fun `the exact name carries the quantity when it stands in the step`() {
        val subject = recipe(
            listOf(TestRecipes.ingredient(1.0, "Stück", "rote Paprikaschote")),
            listOf("Die rote Paprikaschote schneiden und die Paprikaschote wenden."),
        )
        val highlighted = StepAnnotator.annotateSteps(subject, servings = 4).single().filter { it.highlighted }
        assertEquals(listOf("rote Paprikaschote", "Paprikaschote"), highlighted.map { it.text })
        assertEquals("1 Stück", highlighted[0].amount)
        assertNull(highlighted[1].amount)
    }

    @Test
    fun `a short form carries the quantity when the exact name is missing`() {
        val subject = recipe(
            listOf(TestRecipes.ingredient(1.0, "Stück", "rote Paprikaschote")),
            listOf("Die Paprikaschote schneiden."),
        )
        val highlighted = StepAnnotator.annotateSteps(subject, servings = 4).single().filter { it.highlighted }
        assertEquals(listOf("Paprikaschote"), highlighted.map { it.text })
        assertEquals("1 Stück", highlighted.single().amount)
    }

    @Test
    fun `an ingredient without a quantity is highlighted without an amount`() {
        val subject = recipe(
            listOf(TestRecipes.ingredient(null, "", "Salz")),
            listOf("Salz darüberstreuen."),
        )
        assertEquals(
            listOf(
                StepSegment("Salz", highlighted = true, amount = null),
                StepSegment(" darüberstreuen.", highlighted = false),
            ),
            StepAnnotator.annotateSteps(subject, servings = 4).single(),
        )
    }

    @Test
    fun `a step without an ingredient stays plain`() {
        val subject = recipe(listOf(TestRecipes.ingredient(1.0, "g", "Salz")), listOf("Wasser aufsetzen."))
        assertEquals(
            listOf(listOf(StepSegment("Wasser aufsetzen.", highlighted = false))),
            StepAnnotator.annotateSteps(subject, servings = 4),
        )
    }

    @Test
    fun `every step gets one list of segments`() {
        val subject = recipe(listOf(TestRecipes.ingredient(1.0, "g", "Salz")), listOf("A.", "B.", "C."))
        assertEquals(3, StepAnnotator.annotateSteps(subject, servings = 4).size)
    }
}
