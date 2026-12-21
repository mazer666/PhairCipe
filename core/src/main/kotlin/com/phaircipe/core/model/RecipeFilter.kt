package com.phaircipe.core.model

/**
 * The sort order of the recipe list.
 *
 * [CATEGORY] groups by collection, region and category; [TITLE] is alphabetical.
 *
 * Usage: `filter.copy(sort = RecipeSort.TITLE)`.
 */
enum class RecipeSort {
    CATEGORY,
    TITLE,
}

/**
 * How several selected tags work together.
 *
 * [ANY] shows a recipe that has at least one of the tags, [ALL] only a recipe
 * that has every selected tag.
 *
 * Usage: `filter.copy(tagMode = TagMode.ALL)`.
 */
enum class TagMode {
    ANY,
    ALL,
}

/**
 * The active filter of the recipe list.
 *
 * A null [collection], [region] or [category] means "all". The filter is a
 * value: the list is always derived from it, never stored separately.
 *
 * Usage: `RecipeQuery.filterRecipes(recipes, filter)`.
 */
data class RecipeFilter(
    val query: String = "",
    val collection: RecipeCollection? = null,
    val region: String? = null,
    val category: String? = null,
    val sort: RecipeSort = RecipeSort.CATEGORY,
    val tags: Set<String> = emptySet(),
    val tagMode: TagMode = TagMode.ANY,
) {
    /** True when the filter does not restrict the list in any way. */
    val isEmpty: Boolean
        get() = query.isBlank() &&
            collection == null &&
            region == null &&
            category == null &&
            tags.isEmpty()
}
