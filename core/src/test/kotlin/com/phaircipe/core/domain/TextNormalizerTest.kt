package com.phaircipe.core.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Tests of [TextNormalizer].
 *
 * The expected strings are the output of the TypeScript original of
 * Discophery on the same inputs (parity check, 2026-12-20).
 */
class TextNormalizerTest {
    @Test
    fun `umlauts and the sharp s are folded`() {
        val inputs = listOf("Möhren", "Straße", "Paprika", "ÄÖÜ", "Café", "KI-generiert", "")
        val expected = listOf("mohren", "strasse", "paprika", "aou", "cafe", "ki-generiert", "")
        assertEquals(expected, inputs.map { TextNormalizer.normalize(it) })
    }

    @Test
    fun `normalising twice does not change the text`() {
        val once = TextNormalizer.normalize("Zürcher Geschnetzeltes mit Möhren")
        assertEquals(once, TextNormalizer.normalize(once))
    }
}
