package com.phaircipe.core.domain

import com.phaircipe.core.model.Recipe
import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeFilter
import com.phaircipe.core.model.RecipeSort
import com.phaircipe.core.model.TagMode
import java.text.Collator
import java.util.Locale

/**
 * Filters and sorts the recipe list.
 *
 * Every function is pure: the same recipes and the same filter always give the
 * same result, which is what makes the list testable without a user interface.
 *
 * Usage: `RecipeQuery.filterRecipes(recipes, filter, index)`.
 */
object RecipeQuery {
    /** The short description of a recipe on a card: "Region · Kategorie". */
    fun describe(recipe: Recipe): String {
        val parts = mutableListOf(recipe.region)
        if (!recipe.category.isNullOrEmpty()) parts.add(recipe.category)
        return parts.joinToString(" · ")
    }

    /** True when the recipe has the selected tags, as [mode] demands. */
    fun matchesTags(recipe: Recipe, tags: Set<String>, mode: TagMode): Boolean {
        if (tags.isEmpty()) return true
        val own = recipe.tags.toSet()
        return when (mode) {
            TagMode.ALL -> tags.all { it in own }
            TagMode.ANY -> tags.any { it in own }
        }
    }

    /**
     * The recipes that pass the filter: collection, region, category, tags and
     * the search query, in that order.
     */
    fun filterRecipes(
        recipes: List<Recipe>,
        filter: RecipeFilter,
        index: RecipeSearchIndex,
    ): List<Recipe> = recipes.filter { recipe ->
        val collection = filter.collection
        if (collection != null && recipe.collection != collection) return@filter false
        val region = filter.region
        if (region != null && recipe.region != region) return@filter false
        val category = filter.category
        if (category != null && recipe.category.orEmpty() != category) return@filter false
        if (!matchesTags(recipe, filter.tags, filter.tagMode)) return@filter false
        index.matches(recipe.id, filter.query)
    }

    /**
     * The number of recipes per tag, ignoring the tag selection itself.
     *
     * The filter bar shows these numbers, so that a tag with no hit in the
     * current selection can be hidden.
     */
    fun countTags(
        recipes: List<Recipe>,
        filter: RecipeFilter,
        index: RecipeSearchIndex,
    ): Map<String, Int> {
        val counts = linkedMapOf<String, Int>()
        for (tag in RecipeVocabulary.TAG_ORDER) counts[tag] = 0
        for (recipe in recipes) {
            val collection = filter.collection
            if (collection != null && recipe.collection != collection) continue
            val region = filter.region
            if (region != null && recipe.region != region) continue
            val category = filter.category
            if (category != null && recipe.category.orEmpty() != category) continue
            if (!index.matches(recipe.id, filter.query)) continue
            for (tag in recipe.tags) counts[tag] = (counts[tag] ?: 0) + 1
        }
        return counts
    }

    /**
     * Sorts a copy of the list: by collection, region, category and title, or
     * alphabetically by title. The collation is German.
     */
    fun sortRecipes(recipes: List<Recipe>, sort: RecipeSort): List<Recipe> {
        val collator = Collator.getInstance(Locale.GERMAN)
        return when (sort) {
            RecipeSort.TITLE -> recipes.sortedWith { a, b -> collator.compare(a.title, b.title) }
            RecipeSort.CATEGORY -> recipes.sortedWith(
                compareBy<Recipe> { RecipeCollection.ORDER.indexOf(it.collection) }
                    .thenBy(collator) { it.region }
                    .thenBy(collator) { it.category.orEmpty() }
                    .thenBy(collator) { it.title },
            )
        }
    }

    /** The regions of a collection, alphabetically. Null means all collections. */
    fun regionsFor(recipes: List<Recipe>, collection: RecipeCollection?): List<String> {
        val collator = Collator.getInstance(Locale.GERMAN)
        return recipes
            .filter { collection == null || it.collection == collection }
            .map { it.region }
            .distinct()
            .sortedWith(collator)
    }

    /**
     * The categories of a collection and a region, alphabetically. Null means
     * "all". A recipe without a category contributes nothing.
     */
    fun categoriesFor(
        recipes: List<Recipe>,
        collection: RecipeCollection?,
        region: String?,
    ): List<String> {
        val collator = Collator.getInstance(Locale.GERMAN)
        return recipes
            .filter { collection == null || it.collection == collection }
            .filter { region == null || it.region == region }
            .mapNotNull { it.category?.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedWith(collator)
    }
}
