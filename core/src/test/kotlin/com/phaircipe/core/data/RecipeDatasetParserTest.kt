package com.phaircipe.core.data

import com.phaircipe.core.model.ImageSource
import com.phaircipe.core.model.Origin
import com.phaircipe.core.model.RecipeCollection
import com.phaircipe.core.model.RecipeSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * Tests of [RecipeDatasetParser]: a valid dataset is read completely, and
 * everything the app relies on is refused with a message that names the rule.
 */
class RecipeDatasetParserTest {
    private fun dataset(vararg recipes: String): String =
        """{"version":1,"generated":"2026-12-05","source":"test","counts":{"total":1},"recipes":[${recipes.joinToString(",")}]}"""

    private fun recipe(
        id: String = "a",
        title: String = "A",
        collection: String = "europa",
        servings: Int = 2,
        image: String = "a.webp",
        ingredients: String = """[{"amount":2.0,"unit":"g","item":"Salz","note":null,"group":null,"estimated":false}]""",
        steps: String = """[{"text":"Salz.","group":null}]""",
        extra: String = "",
    ): String = """{
        "id":"$id","title":"$title","collection":"$collection","region":"Europa","category":null,
        "servings":$servings,"servingsEstimated":false,"servingsNote":null,"image":"$image","imageSource":"ai",
        "description":null,"tip":null,"details":[],"dataNotes":[],"origin":"eigen","sourceLabel":null,
        "sourcePages":[],"ingredients":$ingredients,"steps":$steps,"sides":[]$extra
    }"""

    @Test
    fun `a valid dataset is read completely`() {
        val data = RecipeDatasetParser.parse(dataset(recipe()))
        assertEquals(1, data.version)
        assertEquals("2026-12-05", data.generated)
        assertEquals("test", data.source)
        val parsed = data.recipes.single()
        assertEquals("a", parsed.id)
        assertEquals(RecipeCollection.EUROPA, parsed.collection)
        assertEquals(ImageSource.AI, parsed.imageSource)
        assertEquals(Origin.OWN, parsed.origin)
        assertEquals(2.0, parsed.ingredients.single().amount!!, 0.0)
        assertNull(parsed.sourceLabel)
        assertEquals(emptyList<RecipeSide>(), parsed.sides)
    }

    @Test
    fun `optional fields may be missing`() {
        val minimal = """{"id":"a","title":"A","collection":"europa","region":"Europa","servings":2,
            "image":"a.webp","imageSource":"ai","origin":"eigen","ingredients":[{"item":"Salz"}],
            "steps":[{"text":"Salz."}]}"""
        val parsed = RecipeDatasetParser.parse(dataset(minimal)).recipes.single()
        assertNull(parsed.category)
        assertNull(parsed.ingredients.single().amount)
        assertEquals(emptyList<String>(), parsed.tags)
    }

    @Test
    fun `an unknown field is ignored`() {
        val parsed = RecipeDatasetParser.parse(dataset(recipe(extra = ",\"neu\":1"))).recipes.single()
        assertEquals("a", parsed.id)
    }

    @Test
    fun `broken json is a dataset error`() {
        assertThrows(DatasetException::class.java) { RecipeDatasetParser.parse("{") }
        assertThrows(DatasetException::class.java) { RecipeDatasetParser.parse("") }
    }

    @Test
    fun `a missing required field is a dataset error`() {
        val withoutTitle = """{"id":"a","collection":"europa","region":"Europa","servings":2,"image":"a.webp",
            "imageSource":"ai","origin":"eigen","ingredients":[{"item":"Salz"}],"steps":[{"text":"Salz."}]}"""
        assertThrows(DatasetException::class.java) { RecipeDatasetParser.parse(dataset(withoutTitle)) }
    }

    @Test
    fun `an unknown collection is a dataset error`() {
        assertThrows(DatasetException::class.java) {
            RecipeDatasetParser.parse(dataset(recipe(collection = "mars")))
        }
    }

    @Test
    fun `an empty dataset is a dataset error`() {
        assertThrows(DatasetException::class.java) { RecipeDatasetParser.parse(dataset()) }
    }

    @Test
    fun `a duplicate id is a dataset error`() {
        val error = assertThrows(DatasetException::class.java) {
            RecipeDatasetParser.parse(dataset(recipe(), recipe()))
        }
        assertEquals(true, error.message!!.contains("not unique"))
        assertEquals(true, error.message!!.contains("(a)"))
    }

    @Test
    fun `a photo name that is not a plain file name is a dataset error`() {
        for (name in listOf("../a.webp", "a/b.webp", "a.png", "")) {
            assertThrows(DatasetException::class.java) {
                RecipeDatasetParser.parse(dataset(recipe(image = name)))
            }
        }
    }

    @Test
    fun `a recipe without ingredients or steps is a dataset error`() {
        assertThrows(DatasetException::class.java) {
            RecipeDatasetParser.parse(dataset(recipe(ingredients = "[]")))
        }
        assertThrows(DatasetException::class.java) {
            RecipeDatasetParser.parse(dataset(recipe(steps = "[]")))
        }
    }

    @Test
    fun `a number of servings below one is a dataset error`() {
        assertThrows(DatasetException::class.java) {
            RecipeDatasetParser.parse(dataset(recipe(servings = 0)))
        }
    }

    @Test
    fun `a negative quantity is a dataset error`() {
        val negative = """[{"amount":-2.0,"unit":"g","item":"Salz","note":null,"group":null,"estimated":false}]"""
        assertThrows(DatasetException::class.java) {
            RecipeDatasetParser.parse(dataset(recipe(ingredients = negative)))
        }
    }

    @Test
    fun `an id that is not a slug is a dataset error`() {
        for (id in listOf("", "A", "mit leerzeichen", "a/b", "ä", "a?b=1")) {
            assertThrows(DatasetException::class.java) {
                RecipeDatasetParser.parse(dataset(recipe(id = id)))
            }
        }
        assertEquals("a-1", RecipeDatasetParser.parse(dataset(recipe(id = "a-1"))).recipes.single().id)
    }

    @Test
    fun `an empty title is a dataset error`() {
        assertThrows(DatasetException::class.java) {
            RecipeDatasetParser.parse(dataset(recipe(title = "")))
        }
    }
}
