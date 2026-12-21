package com.phaircipe.core.domain

import com.phaircipe.core.TestRecipes
import com.phaircipe.core.model.RecipeSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests of [ShareText]: the text that is copied or handed to another app.
 *
 * The German words are a fixture of the test, not a default of the code: the
 * app passes the words of its string resources, so that the text follows the
 * language of the interface.
 */
class ShareTextTest {
    private val recipe = TestRecipes.byId("a").copy(
        description = "Ein Klassiker aus Zürich.",
        tip = "Mit Zitronensaft ablöschen.",
        sides = listOf(RecipeSide("Dazu passt", listOf("Grüner Salat"))),
    )

    private val german = ShareLabels(
        ingredients = "Zutaten:",
        steps = "Zubereitung:",
        sides = "Beilagen & Saucen:",
        tip = "Tipp:",
        photoNote = "Foto: KI-generiert.",
        link = "Rezept ansehen:",
        portions = { count -> if (count == 1) "1 Portion" else "$count Portionen" },
    )

    @Test
    fun `the text carries title, ingredients, steps, sides, tip and link`() {
        val expected = listOf(
            "Zürcher Geschnetzeltes",
            "Europa · Schweiz · 4 Portionen",
            "",
            "Ein Klassiker aus Zürich.",
            "",
            "Zutaten:",
            "• 400 g Hähnchenbrust",
            "• 2 Stück Zwiebeln",
            "",
            "Zubereitung:",
            "1. Zwiebeln anbraten, Hähnchenbrust zugeben.",
            "",
            "Beilagen & Saucen:",
            "• Grüner Salat",
            "",
            "Tipp: Mit Zitronensaft ablöschen.",
            "",
            "Foto: KI-generiert.",
            "Rezept ansehen: https://example.org/#rezept/a",
        ).joinToString("\n")
        assertEquals(expected, ShareText.build(recipe, 4, "https://example.org/#rezept/a", true, german))
    }

    @Test
    fun `the quantities follow the chosen number of servings`() {
        val text = ShareText.build(recipe, 8, "u", includeSides = true, german)
        assertTrue(text.contains("• 800 g Hähnchenbrust"))
        assertTrue(text.contains("• 4 Stück Zwiebeln"))
        assertTrue(text.contains("8 Portionen"))
    }

    @Test
    fun `one serving is singular`() {
        assertTrue(ShareText.build(recipe, 1, "u", includeSides = false, german).contains("1 Portion\n"))
    }

    @Test
    fun `the sides can be left out`() {
        val text = ShareText.build(recipe, 4, "u", includeSides = false, german)
        assertFalse(text.contains("Beilagen & Saucen:"))
        assertFalse(text.contains("Grüner Salat"))
    }

    @Test
    fun `a recipe without description, tip and category omits the empty parts`() {
        val expected = listOf(
            "Ärger mit Umlauten",
            "Einzelrezepte · 1 Portion",
            "",
            "Zutaten:",
            "• 1 Prise Salz",
            "",
            "Zubereitung:",
            "1. Salz darüberstreuen.",
            "",
            "Foto: KI-generiert.",
            "Rezept ansehen: u",
        ).joinToString("\n")
        assertEquals(expected, ShareText.build(TestRecipes.byId("f"), 1, "u", includeSides = true, german))
    }

    @Test
    fun `the words of the text come from the labels`() {
        val english = ShareLabels(
            ingredients = "Ingredients:",
            steps = "Preparation:",
            sides = "Sides & sauces:",
            tip = "Tip:",
            photoNote = "Photo: AI-generated.",
            link = "View recipe:",
            portions = { count -> if (count == 1) "1 portion" else "$count portions" },
        )
        val text = ShareText.build(recipe, 4, "u", includeSides = true, english)
        assertTrue(text.contains("Ingredients:"))
        assertTrue(text.contains("Preparation:"))
        assertTrue(text.contains("Sides & sauces:"))
        assertTrue(text.contains("Tip: Mit Zitronensaft ablöschen."))
        assertTrue(text.contains("Photo: AI-generated."))
        assertTrue(text.contains("View recipe: u"))
        assertTrue(text.contains("4 portions"))
        // The recipe itself stays German in every language.
        assertTrue(text.contains("Zürcher Geschnetzeltes"))
        assertTrue(text.contains("• 400 g Hähnchenbrust"))
        assertFalse(text.contains("Zutaten:"))
    }
}
