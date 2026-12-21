package com.phaircipe.core.domain

import com.phaircipe.core.model.Recipe

/**
 * The searchable text of every recipe, normalised once.
 *
 * WHY a separate index: the search runs on every keystroke over more than
 * eight hundred recipes. Building and normalising the haystack of a recipe
 * each time would repeat the same work hundreds of times per keystroke; the
 * index does it once, when the dataset is loaded.
 *
 * Usage: `val index = RecipeSearchIndex(recipes); index.matches(recipe.id, "paprika")`.
 */
class RecipeSearchIndex(recipes: List<Recipe>) {
    private val haystacks: Map<String, String> =
        recipes.associate { recipe -> recipe.id to haystackOf(recipe) }

    /**
     * True when the recipe matches [query].
     *
     * An empty query matches every recipe. The query is compared as a
     * substring, so "kartoffel" finds "Kartoffelsalat".
     */
    fun matches(recipeId: String, query: String): Boolean {
        val needle = TextNormalizer.normalize(query).trim()
        if (needle.isEmpty()) return true
        val haystack = haystacks[recipeId] ?: return false
        return haystack.contains(needle)
    }

    /** Builds the searchable text of a recipe. */
    companion object {
        /**
         * The searchable text of a recipe: title, region, category, the
         * collection name, the tag names and every ingredient name.
         */
        fun haystackOf(recipe: Recipe): String {
            val parts = mutableListOf(
                recipe.title,
                recipe.region,
                recipe.category.orEmpty(),
                recipe.collection.label,
            )
            for (tag in recipe.tags) parts.add(RecipeVocabulary.tagLabel(tag))
            for (ingredient in recipe.ingredients) parts.add(ingredient.item)
            return TextNormalizer.normalize(parts.joinToString(" | "))
        }
    }
}
