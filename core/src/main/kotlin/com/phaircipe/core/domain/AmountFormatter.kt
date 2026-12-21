package com.phaircipe.core.domain

import com.phaircipe.core.model.Ingredient
import com.phaircipe.core.model.Recipe
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Formats and scales ingredient quantities the way a cook reads them.
 *
 * Counts are shown with kitchen fractions ("1 ½"), weights and volumes are
 * rounded to the precision that makes sense for the unit. The rules are the
 * ones of the Discophery web app, so that a scaled recipe reads identically.
 *
 * Usage: `AmountFormatter.ingredientText(ingredient, factor)`.
 */
object AmountFormatter {
    /** Units that are read as a weight or a volume and are rounded. */
    private val MEASURE_UNITS = setOf("g", "kg", "ml", "l", "cm", "mm")

    /** The fractions a kitchen uses, with the glyph that is shown. */
    private val FRACTIONS = listOf(
        0.125 to "⅛",
        0.25 to "¼",
        0.3333 to "⅓",
        0.5 to "½",
        0.6667 to "⅔",
        0.75 to "¾",
    )

    /** The highest number of servings the stepper offers. */
    const val MAX_SERVINGS = 24

    /**
     * Formats a count with kitchen fractions: 1.5 becomes "1 ½", 0.25 becomes
     * "¼", 12.4 becomes "12".
     */
    fun formatCount(value: Double): String {
        if (value >= 10) return value.roundToInt().toString()
        val whole = floor(value + 0.0001).toInt()
        val rest = value - whole
        for ((fraction, glyph) in FRACTIONS) {
            if (abs(rest - fraction) < 0.04) {
                return (if (whole > 0) whole.toString() else "") + glyph
            }
        }
        if (rest < 0.04) return whole.toString()
        return trimDecimals(value, 1)
    }

    /**
     * Formats a quantity for its unit. A weight or a volume keeps one decimal
     * below ten and two decimals below one; everything else is a count.
     * A value that is not positive or not finite formats as an empty string.
     */
    fun formatAmount(value: Double, unit: String): String {
        if (!value.isFinite() || value <= 0) return ""
        if (unit.trim() in MEASURE_UNITS) {
            if (value >= 10) return value.roundToInt().toString()
            if (value >= 1) return trimDecimals(value, 1)
            return trimDecimals(value, 2)
        }
        return formatCount(value)
    }

    /** Scales a quantity by [factor]; a recipe without a quantity stays null. */
    fun scaleAmount(amount: Double?, factor: Double): Double? = amount?.times(factor)

    /** The factor between the chosen number of servings and the recipe's own. */
    fun servingsFactor(recipe: Recipe, servings: Int): Double {
        val base = if (recipe.servings > 0) recipe.servings else 1
        return servings.toDouble() / base.toDouble()
    }

    /**
     * The text of one ingredient line: quantity, unit and name, scaled by
     * [factor]. A line without a quantity is the name alone.
     */
    fun ingredientText(ingredient: Ingredient, factor: Double): String {
        val scaled = scaleAmount(ingredient.amount, factor)
        val parts = mutableListOf<String>()
        if (scaled != null) {
            val amount = formatAmount(scaled, ingredient.unit)
            if (amount.isNotEmpty()) parts.add(amount)
            if (ingredient.unit.isNotEmpty()) parts.add(ingredient.unit)
        }
        parts.add(ingredient.item)
        return parts.joinToString(" ")
    }

    /**
     * The quantity and the unit of an ingredient line, scaled by [factor], as
     * they are shown in the amount column — empty when there is no quantity.
     */
    fun amountColumn(ingredient: Ingredient, factor: Double): String {
        val scaled = scaleAmount(ingredient.amount, factor) ?: return ""
        val amount = formatAmount(scaled, ingredient.unit)
        if (amount.isEmpty()) return ""
        return if (ingredient.unit.isEmpty()) amount else "$amount ${ingredient.unit}"
    }

    /**
     * Rounds to [digits] decimals and removes trailing zeros.
     *
     * Locale.ROOT keeps the decimal point: a German device must not turn
     * "1.5" into "1,5" in a place where the dataset uses a point.
     */
    private fun trimDecimals(value: Double, digits: Int): String {
        var text = String.format(Locale.ROOT, "%.${digits}f", value)
        if (text.contains('.')) {
            while (text.endsWith('0')) text = text.dropLast(1)
            if (text.endsWith('.')) text = text.dropLast(1)
        }
        return text
    }
}
