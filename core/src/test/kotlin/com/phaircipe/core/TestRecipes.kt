package com.phaircipe.core

import com.phaircipe.core.model.ImageSource
import com.phaircipe.core.model.Ingredient
import com.phaircipe.core.model.Origin
import com.phaircipe.core.model.Recipe
import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeStep

/**
 * The recipes every test works with.
 *
 * The fixture is the one the parity check against the TypeScript original of
 * Discophery used (2026-12-20): the expected values in the tests were produced
 * by the original functions on exactly these recipes, so a difference between
 * the port and the original shows up as a failed test.
 *
 * Usage: `val recipes = TestRecipes.fixture()`.
 */
object TestRecipes {
    /** An ingredient with the given quantity, unit and name. */
    fun ingredient(amount: Double?, unit: String, item: String): Ingredient =
        Ingredient(amount = amount, unit = unit, item = item)

    /** The six recipes of the fixture, in a fixed order. */
    fun fixture(): List<Recipe> = listOf(
        recipe(
            id = "a",
            title = "Zürcher Geschnetzeltes",
            collection = RecipeCollection.EUROPA,
            region = "Europa",
            category = "Schweiz",
            servings = 4,
            tags = listOf("huhn", "pfanne"),
            ingredients = listOf(ingredient(400.0, "g", "Hähnchenbrust"), ingredient(2.0, "Stück", "Zwiebeln")),
            steps = listOf("Zwiebeln anbraten, Hähnchenbrust zugeben."),
        ),
        recipe(
            id = "b",
            title = "Apfelstrudel",
            collection = RecipeCollection.EUROPA,
            region = "Europa",
            category = "Österreich & Deutschland",
            servings = 6,
            tags = listOf("dessert", "backen"),
            ingredients = listOf(ingredient(250.0, "g", "Mehl")),
            steps = listOf("Mehl zu einem Teig verkneten."),
        ),
        recipe(
            id = "c",
            title = "Pad Thai",
            collection = RecipeCollection.ASIEN,
            region = "Asien",
            category = "Thailand",
            servings = 2,
            tags = listOf("schnell"),
            ingredients = listOf(ingredient(200.0, "g", "Reisnudeln"), ingredient(null, "", "Erdnüsse")),
            steps = listOf("Reisnudeln einweichen."),
        ),
        recipe(
            id = "d",
            title = "Sauce Bolognese",
            collection = RecipeCollection.EUROPA,
            region = "Europa",
            category = "Italien",
            servings = 4,
            tags = listOf("zubehör", "sauce"),
            ingredients = listOf(ingredient(500.0, "g", "Rindfleisch")),
            steps = listOf("Rindfleisch anbraten."),
        ),
        recipe(
            id = "e",
            title = "Cheeseburger",
            collection = RecipeCollection.US_KLASSIKER,
            region = "Nordamerika",
            category = "Burger",
            servings = 2,
            tags = listOf("sandwich"),
            ingredients = listOf(ingredient(2.0, "Stück", "Brötchen")),
            steps = listOf("Brötchen aufschneiden."),
        ),
        recipe(
            id = "f",
            title = "Ärger mit Umlauten",
            collection = RecipeCollection.EINZELREZEPTE,
            region = "Einzelrezepte",
            category = null,
            servings = 1,
            tags = emptyList(),
            ingredients = listOf(ingredient(1.0, "Prise", "Salz")),
            steps = listOf("Salz darüberstreuen."),
        ),
    )

    /** The fixture recipe with the given id. */
    fun byId(id: String): Recipe = fixture().first { it.id == id }

    private fun recipe(
        id: String,
        title: String,
        collection: RecipeCollection,
        region: String,
        category: String?,
        servings: Int,
        tags: List<String>,
        ingredients: List<Ingredient>,
        steps: List<String>,
    ): Recipe = Recipe(
        id = id,
        title = title,
        collection = collection,
        region = region,
        category = category,
        servings = servings,
        image = "$id.webp",
        imageSource = ImageSource.AI,
        tags = tags,
        origin = Origin.OWN,
        ingredients = ingredients,
        steps = steps.map { RecipeStep(it) },
    )
}
