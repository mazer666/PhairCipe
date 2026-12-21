package com.phaircipe.core.domain

import java.text.Normalizer
import java.util.Locale

/**
 * Normalises text for the search: lower case, "ß" as "ss", no diacritics.
 *
 * A search for "mobhren" has to find "Möhren", and a search for "strasse"
 * has to find "Straße". The interface never shows the normalised text.
 *
 * Usage: `TextNormalizer.normalize(query)`.
 */
object TextNormalizer {
    private val DIACRITICS = Regex("[\\u0300-\\u036f]")

    /** The normalised form of [text]; an empty string stays empty. */
    fun normalize(text: String): String {
        val lowered = text.lowercase(Locale.ROOT).replace("ß", "ss")
        val decomposed = Normalizer.normalize(lowered, Normalizer.Form.NFD)
        return DIACRITICS.replace(decomposed, "")
    }
}
