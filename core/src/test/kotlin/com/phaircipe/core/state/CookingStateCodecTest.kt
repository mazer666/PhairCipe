package com.phaircipe.core.state

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests of [CookingStateCodec]: the state survives the round trip, and a
 * stored text that cannot be read never keeps the app from starting.
 */
class CookingStateCodecTest {
    private val state = CookingState(
        checkedSteps = mapOf("a" to setOf(2, 0), "b" to setOf(1)),
        checkedIngredients = mapOf("a" to setOf(1)),
        servings = mapOf("a" to 8),
        daily = DailyState("2026-12-20", "c"),
        sidesEnabled = false,
    )

    @Test
    fun `a state survives the round trip`() {
        assertEquals(state, CookingStateCodec.decode(CookingStateCodec.encode(state)))
    }

    @Test
    fun `the empty state survives the round trip`() {
        val empty = CookingState()
        assertEquals(empty, CookingStateCodec.decode(CookingStateCodec.encode(empty)))
    }

    @Test
    fun `the stored text is json with sorted indices`() {
        val text = CookingStateCodec.encode(state)
        assertTrue(text.contains("\"a\":[0,2]"))
        assertTrue(text.contains("\"sidesEnabled\":false"))
    }

    @Test
    fun `broken text decodes to the empty state`() {
        assertEquals(CookingState(), CookingStateCodec.decode("not json"))
        assertEquals(CookingState(), CookingStateCodec.decode(""))
        assertEquals(CookingState(), CookingStateCodec.decode("[]"))
        assertNull(CookingStateCodec.decodeOrNull("{"))
    }

    @Test
    fun `unknown fields are ignored and missing fields take their default`() {
        val decoded = CookingStateCodec.decode("""{"neu":1,"steps":{"a":[-1,2]}}""")
        assertEquals(mapOf("a" to setOf(2)), decoded.checkedSteps)
        assertEquals(emptyMap<String, Set<Int>>(), decoded.checkedIngredients)
        assertNull(decoded.daily)
        assertTrue(decoded.sidesEnabled)
    }

    @Test
    fun `a stored number of servings outside the range is dropped`() {
        val decoded = CookingStateCodec.decode("""{"servings":{"a":99,"b":4}}""")
        assertEquals(mapOf("b" to 4), decoded.servings)
    }

    @Test
    fun `the recipe of the day survives`() {
        val decoded = CookingStateCodec.decode("""{"daily":{"date":"2026-12-20","recipeId":"c"}}""")
        assertEquals(DailyState("2026-12-20", "c"), decoded.daily)
    }
}
