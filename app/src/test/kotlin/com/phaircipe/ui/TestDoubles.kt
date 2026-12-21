package com.phaircipe.ui

import com.phaircipe.core.domain.RecipeSearchIndex
import com.phaircipe.core.model.ImageSource
import com.phaircipe.core.model.Ingredient
import com.phaircipe.core.model.Origin
import com.phaircipe.core.model.Recipe
import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeData
import com.phaircipe.core.model.RecipeSide
import com.phaircipe.core.model.RecipeStep
import com.phaircipe.data.AppStateStore
import com.phaircipe.data.RecipeRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/**
 * The recipes the app tests work with: a sauce that is an accessory, a stew
 * that names the sauce as a side, and a salad.
 *
 * The fixture is small enough to reason about and covers the rules the app
 * relies on: a side that links to a recipe, a recipe without a quantity, and
 * a recipe that is not a candidate for the recipe of the day.
 */
internal object TestData {
    val sauce = Recipe(
        id = "sauce",
        title = "Sauce",
        collection = RecipeCollection.KLASSIKER,
        region = "Frankreich",
        category = "Sauce",
        servings = 4,
        image = "sauce.webp",
        imageSource = ImageSource.AI,
        origin = Origin.OWN,
        tags = listOf("zubehör"),
        ingredients = listOf(Ingredient(amount = 400.0, unit = "g", item = "Tomaten")),
        steps = listOf(RecipeStep(text = "Tomaten kochen.")),
    )

    val stew = Recipe(
        id = "stew",
        title = "Eintopf",
        collection = RecipeCollection.EUROPA,
        region = "Deutschland",
        category = "Eintopf",
        servings = 2,
        image = "stew.webp",
        imageSource = ImageSource.AI,
        origin = Origin.OWN,
        tags = listOf("ein-topf"),
        ingredients = listOf(
            Ingredient(amount = 500.0, unit = "g", item = "Kartoffeln"),
            Ingredient(item = "Salz"),
        ),
        steps = listOf(
            RecipeStep(text = "Kartoffeln schneiden."),
            RecipeStep(text = "Alles kochen."),
        ),
        sides = listOf(RecipeSide(label = "Dazu passt", items = listOf("Sauce"))),
    )

    val salad = Recipe(
        id = "salad",
        title = "Salat",
        collection = RecipeCollection.EUROPA,
        region = "Italien",
        category = "Salat",
        servings = 2,
        image = "salad.webp",
        imageSource = ImageSource.AI,
        origin = Origin.OWN,
        tags = listOf("vegetarisch", "schnell"),
        ingredients = listOf(Ingredient(amount = 1.0, item = "Kopfsalat")),
        steps = listOf(RecipeStep(text = "Salat waschen.")),
    )

    val data = RecipeData(
        version = 1,
        generated = "2026-01-01",
        source = "test",
        counts = mapOf("total" to 3),
        recipes = listOf(sauce, stew, salad),
    )

    /** The date every test works with, so that the recipe of the day is fixed. */
    val today: LocalDate = LocalDate.of(2026, 2, 3)

    /** The dataset in the shape the controller keeps it in. */
    fun loaded(data: RecipeData = TestData.data): RecipesLoadState.Loaded = RecipesLoadState.Loaded(
        data = data,
        index = RecipeSearchIndex(data.recipes),
        byId = data.recipes.associateBy { it.id },
    )
}

/** A repository that returns the dataset, or fails the first [failures] calls. */
internal class FakeRepository(
    private val data: RecipeData = TestData.data,
    private val failures: Int = 0,
) : RecipeRepository {
    private var attempts = 0

    override suspend fun load(): RecipeData {
        attempts += 1
        if (attempts <= failures) throw com.phaircipe.core.data.DatasetException("broken")
        return data
    }
}

/**
 * A store that keeps the state in memory and remembers what was written.
 *
 * [readDelayMillis] makes a read of the filter take a moment, as a read from a
 * file does: a change that reads the filter and writes it back afterwards can
 * then really overlap with a second one, which is what the controller has to
 * survive.
 */
internal class FakeStore(
    cooking: com.phaircipe.core.state.CookingState = com.phaircipe.core.state.CookingState(),
    filter: com.phaircipe.core.model.RecipeFilter = com.phaircipe.core.model.RecipeFilter(),
    private val readDelayMillis: Long = 0L,
) : AppStateStore {
    private val cookingState = MutableStateFlow(cooking)
    private val filterState = MutableStateFlow(filter)

    override val cooking: Flow<com.phaircipe.core.state.CookingState> = cookingState

    override val filter: Flow<com.phaircipe.core.model.RecipeFilter> = flow {
        filterState.collect { snapshot ->
            if (readDelayMillis > 0) delay(readDelayMillis)
            emit(snapshot)
        }
    }

    override suspend fun updateCooking(
        transform: (com.phaircipe.core.state.CookingState) -> com.phaircipe.core.state.CookingState,
    ) {
        cookingState.update { transform(it) }
    }

    override suspend fun updateFilter(
        transform: (com.phaircipe.core.model.RecipeFilter) -> com.phaircipe.core.model.RecipeFilter,
    ) {
        filterState.update { transform(it) }
    }
}
