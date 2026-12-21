package com.phaircipe.core.domain

import com.phaircipe.core.model.Recipe
import java.util.Locale

/**
 * The side dishes and sauces of a recipe, and the links between the recipes
 * that belong together.
 *
 * A side that exists as a recipe of its own (a recipe tagged "zubehör") becomes
 * a link in the detail view, and an accessory recipe shows the dishes that
 * use it.
 *
 * Usage: `Sides.accessoryFor(item, Sides.accessoryByTitle(recipes))`.
 */
object Sides {
    /** The side sections of a recipe; empty when it names none. */
    fun sidesOf(recipe: Recipe): List<com.phaircipe.core.model.RecipeSide> = recipe.sides

    /** The flat list of all side entries of a recipe. */
    fun sideItems(recipe: Recipe): List<String> = recipe.sides.flatMap { it.items }

    /**
     * The accessory recipes by their lower-case title. When two accessories
     * share a title, the first one wins.
     */
    fun accessoryByTitle(recipes: List<Recipe>): Map<String, Recipe> {
        val map = LinkedHashMap<String, Recipe>()
        for (recipe in recipes) {
            if ("zubehör" !in recipe.tags) continue
            map.putIfAbsent(key(recipe.title), recipe)
        }
        return map
    }

    /** The accessory recipe that belongs to a side entry, or null. */
    fun accessoryFor(item: String, accessories: Map<String, Recipe>): Recipe? =
        accessories[key(item)]

    /** The recipes that name [recipe] as a side, in the order of the list. */
    fun usedIn(recipe: Recipe, recipes: List<Recipe>): List<Recipe> {
        val title = key(recipe.title)
        if (title.isEmpty()) return emptyList()
        return recipes.filter { other ->
            other.id != recipe.id && sideItems(other).any { key(it) == title }
        }
    }

    /** The comparison key of a title: trimmed and lower case. */
    private fun key(title: String): String = title.trim().lowercase(Locale.ROOT)
}
