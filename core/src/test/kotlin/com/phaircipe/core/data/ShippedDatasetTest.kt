package com.phaircipe.core.data

import com.phaircipe.core.domain.DailyRecipePicker
import com.phaircipe.core.domain.RecipeSearchIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

/**
 * The integrity test of the dataset that the app ships.
 *
 * WHY a unit test reads the assets: the parser, the dataset and the photos are
 * three parts that only work together. A test that checks each part alone
 * would not notice a photo that was renamed, or a count that the export
 * announces but does not deliver.
 *
 * The directory is passed by the build (system property
 * `phaircipe.assets.dir`); a missing directory is an error, not a skipped
 * test.
 */
class ShippedDatasetTest {
    private val assetsDir = File(
        System.getProperty("phaircipe.assets.dir")
            ?: error("The system property phaircipe.assets.dir must point at app/src/main/assets"),
    )
    private val data = RecipeDatasetParser.parse(File(assetsDir, "data/recipes.json").readText())
    private val photos = File(assetsDir, "recipes").listFiles()?.filter { it.isFile }.orEmpty()

    @Test
    fun `the shipped dataset has the size the export announces`() {
        assertEquals(data.counts["total"], data.recipes.size)
    }

    @Test
    fun `every recipe has its photo and no photo is without a recipe`() {
        val referenced = data.recipes.map { it.image }.toSet()
        val onDisk = photos.map { it.name }.toSet()
        assertEquals(emptySet<String>(), referenced - onDisk)
        assertEquals(emptySet<String>(), onDisk - referenced)
    }

    @Test
    fun `every photo is a WebP file`() {
        for (photo in photos) {
            val header = photo.inputStream().use { stream ->
                ByteArray(12).also { stream.read(it) }
            }
            assertEquals("${photo.name} is not a RIFF file", "RIFF", String(header, 0, 4, Charsets.US_ASCII))
            assertEquals("${photo.name} is not a WebP file", "WEBP", String(header, 8, 4, Charsets.US_ASCII))
        }
    }

    @Test
    fun `the collections of the export add up`() {
        val perCollection = data.recipes.groupingBy { it.collection.id }.eachCount()
        for ((collection, count) in perCollection) {
            assertEquals(collection, data.counts[collection], count)
        }
    }

    @Test
    fun `the search index knows every recipe`() {
        val index = RecipeSearchIndex(data.recipes)
        assertTrue(data.recipes.all { index.matches(it.id, "") })
    }

    @Test
    fun `a recipe of the day can be chosen`() {
        assertNotNull(DailyRecipePicker.resolve(data.recipes, null, LocalDate.of(2026, 12, 20)))
    }
}
