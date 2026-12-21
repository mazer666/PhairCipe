package com.phaircipe.core.data

import com.phaircipe.core.model.RecipeData
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * The dataset cannot be read: the file is not valid, or it violates a rule
 * that the app relies on.
 *
 * The message names the recipe and the rule, because a dataset error is found
 * by a person who has to fix the export, not by the user.
 *
 * Usage: `catch (error: DatasetException) { show(error.message) }`.
 */
class DatasetException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Reads `recipes.json` and checks the rules the app relies on.
 *
 * Unknown fields are ignored, so that a newer export still opens in an older
 * app. Missing fields, an unknown enum value or a broken rule are errors: the
 * app shows the message instead of a half-empty list.
 *
 * Usage: `val data = RecipeDatasetParser.parse(assets.readText("data/recipes.json"))`.
 */
object RecipeDatasetParser {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * A plain file name of a WebP photo. The name is used to open a file in
     * the assets, so a path separator or ".." must never get through.
     */
    private val IMAGE_NAME = Regex("^[A-Za-z0-9._-]+\\.webp$")

    /**
     * The id of a recipe: lower-case letters, digits and hyphens. The id is
     * part of the link that is shared and printed, so it must not contain a
     * character that has a meaning in an address.
     */
    private val RECIPE_ID = Regex("^[a-z0-9][a-z0-9-]*$")

    /** Parses and validates the dataset text. */
    fun parse(text: String): RecipeData {
        val data = try {
            json.decodeFromString<RecipeData>(text)
        } catch (error: SerializationException) {
            throw DatasetException("The recipe dataset does not match the expected format: ${error.message}", error)
        } catch (error: IllegalArgumentException) {
            throw DatasetException("The recipe dataset does not match the expected format: ${error.message}", error)
        }
        validate(data)
        return data
    }

    /**
     * Checks the rules of the dataset: unique ids, a usable title, at least
     * one serving, a safe photo name, ingredients and steps, and finite
     * quantities.
     */
    fun validate(data: RecipeData) {
        if (data.recipes.isEmpty()) {
            throw DatasetException("The recipe dataset contains no recipes")
        }
        val ids = HashSet<String>()
        data.recipes.forEachIndexed { index, recipe ->
            val where = "recipe #${index + 1} (${recipe.id})"
            if (!RECIPE_ID.matches(recipe.id)) {
                throw DatasetException("$where: the id is not a slug of lower-case letters, digits and hyphens")
            }
            if (!ids.add(recipe.id)) throw DatasetException("$where: the id is not unique")
            if (recipe.title.isBlank()) throw DatasetException("$where: the title is empty")
            if (recipe.servings < 1) throw DatasetException("$where: the number of servings is below one")
            if (!IMAGE_NAME.matches(recipe.image)) {
                throw DatasetException("$where: the photo name is not a plain .webp file name")
            }
            if (recipe.ingredients.isEmpty()) throw DatasetException("$where: the recipe has no ingredients")
            if (recipe.steps.isEmpty()) throw DatasetException("$where: the recipe has no steps")
            recipe.ingredients.forEachIndexed { position, ingredient ->
                val amount = ingredient.amount ?: return@forEachIndexed
                if (!amount.isFinite() || amount < 0) {
                    throw DatasetException("$where: ingredient #${position + 1} has an invalid quantity")
                }
            }
        }
    }
}
