package com.phaircipe.core.domain

import com.phaircipe.core.TestRecipes
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Tests of [IngredientHighlighter].
 *
 * The expected terms and segments are the output of the TypeScript original of
 * Discophery on the same inputs (parity check, 2026-12-20).
 */
class IngredientHighlighterTest {
    private fun ingredient(item: String) = TestRecipes.ingredient(1.0, "", item)

    @Test
    fun `the terms of an ingredient drop the adjective and add singular and short forms`() {
        val names = listOf(
            "rote Paprikaschote", "Kartoffeln (mehlig)", "Ei", "Speisestärke", "frische Kräuter",
            "Hähnchenbrust", "Zwiebeln", "Mehl", "Salz", "abgewaschene Kartoffeln",
            "Knoblauchzehen", "Tomaten", "große Zwiebeln",
        )
        val expected = listOf(
            listOf("rote Paprikaschote", "Paprikaschote", "Paprikaschote"),
            listOf("Kartoffeln", "Kartoffel", "kartoffel"),
            emptyList(),
            listOf("Speisestärke", "stärke"),
            listOf("frische Kräuter", "Kräuter", "Kräuter"),
            listOf("Hähnchenbrust", "hähnchen"),
            listOf("Zwiebeln", "Zwiebel", "zwiebel"),
            listOf("Mehl"),
            listOf("Salz"),
            listOf(
                "abgewaschene Kartoffeln", "Kartoffeln", "Kartoffel", "kartoffel",
                "Kartoffeln", "Kartoffel", "kartoffel",
            ),
            listOf("Knoblauchzehen", "Knoblauchzehe", "knoblauch"),
            listOf("Tomaten", "Tomate", "tomate"),
            listOf("große Zwiebeln", "Zwiebeln", "Zwiebel", "zwiebel", "Zwiebeln", "Zwiebel", "zwiebel"),
        )
        assertEquals(expected, names.map { IngredientHighlighter.termsForIngredient(ingredient(it)) })
    }

    private val list = listOf(
        ingredient("rote Paprikaschote"),
        ingredient("Zwiebeln"),
        ingredient("Tomaten"),
    )

    @Test
    fun `the terms of a list are distinct and longest first`() {
        assertEquals(
            listOf(
                "rote Paprikaschote", "Paprikaschote", "Zwiebeln", "Zwiebel", "zwiebel",
                "Tomaten", "Tomate", "tomate",
            ),
            IngredientHighlighter.ingredientTerms(list),
        )
    }

    @Test
    fun `the preferred term of an ingredient is its longest one, lower case`() {
        assertEquals(
            listOf("rote paprikaschote", "zwiebeln", "tomaten"),
            IngredientHighlighter.preferredTerms(list),
        )
    }

    @Test
    fun `every term points at its ingredient, the first one wins`() {
        val map = IngredientHighlighter.ingredientTermMap(list)
        assertEquals(
            mapOf(
                "rote paprikaschote" to 0,
                "paprikaschote" to 0,
                "zwiebeln" to 1,
                "zwiebel" to 1,
                "tomaten" to 2,
                "tomate" to 2,
            ),
            map,
        )
        val twice = listOf(ingredient("Salz"), ingredient("Salz"))
        assertEquals(0, IngredientHighlighter.ingredientTermMap(twice)["salz"])
    }

    @Test
    fun `the step text is split into plain and highlighted pieces`() {
        val text = "Die rote Paprikaschote und die Zwiebeln in der Pfanne anbraten, " +
            "dann die Tomaten zugeben. Paprikaschote nicht schneiden."
        val expected = listOf(
            HighlightSegment("Die ", false),
            HighlightSegment("rote Paprikaschote", true),
            HighlightSegment(" und die ", false),
            HighlightSegment("Zwiebeln", true),
            HighlightSegment(" in der Pfanne anbraten, dann die ", false),
            HighlightSegment("Tomaten", true),
            HighlightSegment(" zugeben. ", false),
            HighlightSegment("Paprikaschote", true),
            HighlightSegment(" nicht schneiden.", false),
        )
        assertEquals(
            expected,
            IngredientHighlighter.splitHighlights(text, IngredientHighlighter.ingredientTerms(list)),
        )
    }

    @Test
    fun `a term matches only as a whole word and ignores case`() {
        val terms = listOf("Paprikaschote")
        assertEquals(
            listOf(
                HighlightSegment("Die ", false),
                HighlightSegment("paprikaschote", true),
                HighlightSegment(".", false),
            ),
            IngredientHighlighter.splitHighlights("Die paprikaschote.", terms),
        )
        assertEquals(
            listOf(HighlightSegment("Paprikaschoten sind grün.", false)),
            IngredientHighlighter.splitHighlights("Paprikaschoten sind grün.", terms),
        )
        assertEquals(
            listOf(HighlightSegment("Apaprikaschote", false)),
            IngredientHighlighter.splitHighlights("Apaprikaschote", terms),
        )
    }

    @Test
    fun `without terms the text stays one plain piece`() {
        assertEquals(
            listOf(HighlightSegment("Nur Wasser.", false)),
            IngredientHighlighter.splitHighlights("Nur Wasser.", emptyList()),
        )
        assertEquals(
            listOf(HighlightSegment("", false)),
            IngredientHighlighter.splitHighlights("", listOf("Salz")),
        )
    }

    @Test
    fun `a term with regular expression characters is matched literally`() {
        val terms = listOf("Salz (grob)")
        assertEquals(
            listOf(
                HighlightSegment("Etwas ", false),
                HighlightSegment("Salz (grob)", true),
                HighlightSegment(" darüber.", false),
            ),
            IngredientHighlighter.splitHighlights("Etwas Salz (grob) darüber.", terms),
        )
    }
}
