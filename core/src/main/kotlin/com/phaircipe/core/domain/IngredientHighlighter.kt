package com.phaircipe.core.domain

import com.phaircipe.core.model.Ingredient
import java.util.Locale
import java.util.regex.Pattern

/**
 * A piece of a step text: plain, or an ingredient that is highlighted.
 *
 * Usage: `IngredientHighlighter.splitHighlights(step.text, terms).forEach { ... }`.
 */
data class HighlightSegment(val text: String, val highlighted: Boolean)

/**
 * Finds the ingredients of a recipe inside the preparation steps.
 *
 * The ingredient list provides the search terms. Variants are derived from
 * them — without the leading adjective, in singular and plural — so that
 * "Paprika" is found when the ingredient is called "rote Paprikaschote".
 *
 * Usage: `IngredientHighlighter.splitHighlights(text, ingredientTerms(ingredients))`.
 */
object IngredientHighlighter {
    /** Adjectives that stand in front of the actual ingredient name. */
    private val LEADING_WORDS = setOf(
        "abgewaschene", "feine", "feiner", "frisch", "frische", "frisches", "gefrorene",
        "geräucherte", "geräuchertes", "geschnittene", "getrocknete", "grüne", "grüner",
        "grob", "grobe", "große", "großer", "kleine", "kleiner", "klein", "mageres",
        "milde", "roh", "roher", "rote", "roter", "süße", "süßer", "weiße", "weißer",
        "zart", "zarte",
    )

    /** Short forms that may appear in the step text instead of the full name. */
    private val SHORT_FORMS = mapOf(
        "kartoffelmehl" to "mehl",
        "speisestärke" to "stärke",
        "frischkäse" to "käse",
        "rindfleisch" to "rind",
        "schweinefleisch" to "schwein",
        "hähnchenbrust" to "hähnchen",
        "hähnchenschenkel" to "hähnchen",
        "knoblauchzehen" to "knoblauch",
        "zwiebeln" to "zwiebel",
        "möhren" to "möhre",
        "karotten" to "karotte",
        "tomaten" to "tomate",
        "kartoffeln" to "kartoffel",
        "eier" to "ei",
        "bohnen" to "bohne",
        "erbsen" to "erbse",
        "kichererbsen" to "kichererbse",
    )

    private val WHITESPACE = Regex("\\s+")

    /** The search terms of a single ingredient. */
    fun termsForIngredient(ingredient: Ingredient): List<String> {
        val terms = mutableListOf<String>()
        val raw = ingredient.item.substringBefore('(').trim()
        if (raw.isEmpty()) return terms
        val words = raw.split(WHITESPACE).filter { it.isNotEmpty() }
        if (words.isEmpty()) return terms

        val candidates = mutableListOf(raw)
        var index = 0
        while (index < words.size - 1 && words[index].lowercase(Locale.ROOT) in LEADING_WORDS) {
            index += 1
        }
        if (index > 0) candidates.add(words.drop(index).joinToString(" "))

        for (candidate in candidates) {
            val clean = candidate.trim()
            if (clean.length < 3) continue
            terms.add(clean)
            val lastWord = clean.split(WHITESPACE).last()
            if (lastWord.length >= 4 && lastWord != clean) terms.add(lastWord)
            if (lastWord.length >= 5 && lastWord.endsWith("n")) terms.add(lastWord.dropLast(1))
            val short = SHORT_FORMS[lastWord.lowercase(Locale.ROOT)]
            if (short != null) terms.add(short)
        }
        return terms
    }

    /**
     * The search terms of a whole ingredient list: distinct, longest first, so
     * that the longest match wins where two terms overlap.
     */
    fun ingredientTerms(ingredients: List<Ingredient>): List<String> =
        ingredients
            .flatMap { termsForIngredient(it) }
            .distinct()
            .sortedByDescending { it.length }

    /**
     * The most precise term of every ingredient, lower case — usually the full
     * name. The quantity is shown where this term stands.
     */
    fun preferredTerms(ingredients: List<Ingredient>): List<String> =
        ingredients.map { ingredient ->
            termsForIngredient(ingredient)
                .sortedByDescending { it.length }
                .firstOrNull()
                ?.lowercase(Locale.ROOT)
                .orEmpty()
        }

    /**
     * Maps every search term, lower case, to the index of its ingredient. When
     * two ingredients share a term, the first one wins.
     */
    fun ingredientTermMap(ingredients: List<Ingredient>): Map<String, Int> {
        val map = LinkedHashMap<String, Int>()
        ingredients.forEachIndexed { index, ingredient ->
            for (term in termsForIngredient(ingredient)) {
                map.putIfAbsent(term.lowercase(Locale.ROOT), index)
            }
        }
        return map
    }

    /**
     * Splits [text] into plain and highlighted pieces.
     *
     * A term matches only as a whole word: a letter before or after it
     * prevents the match. The comparison ignores case, including the non-ASCII
     * letters of the German text.
     */
    fun splitHighlights(text: String, terms: List<String>): List<HighlightSegment> {
        if (text.isEmpty() || terms.isEmpty()) {
            return listOf(HighlightSegment(text, highlighted = false))
        }
        val alternation = terms.joinToString("|") { Regex.escape(it) }
        val pattern = Pattern.compile(
            "(^|[^\\p{L}])($alternation)(?![\\p{L}])",
            Pattern.CASE_INSENSITIVE or Pattern.UNICODE_CASE,
        )
        val matcher = pattern.matcher(text)
        val segments = mutableListOf<HighlightSegment>()
        var last = 0
        while (matcher.find()) {
            val start = matcher.start() + matcher.group(1).length
            val end = start + matcher.group(2).length
            if (start > last) segments.add(HighlightSegment(text.substring(last, start), false))
            segments.add(HighlightSegment(text.substring(start, end), true))
            last = end
        }
        if (last < text.length) segments.add(HighlightSegment(text.substring(last), false))
        return segments.ifEmpty { listOf(HighlightSegment(text, false)) }
    }
}
