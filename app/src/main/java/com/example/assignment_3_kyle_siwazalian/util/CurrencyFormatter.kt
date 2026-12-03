package com.example.assignment_3_kyle_siwazalian.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

/**
 * Formats integer cent amounts into US dollar currency strings and parses dollar inputs safely.
 */
object CurrencyFormatter {

    private val ONE_HUNDRED = BigDecimal(100)

    fun formatCents(cents: Int): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        return formatter.format(cents / 100.0)
    }

    /**
     * Formats integer cent amounts into plain decimal input strings (e.g., `"5.49"`).
     */
    fun formatPlainDollars(cents: Int): String {
        return String.format(Locale.US, "%.2f", cents / 100.0)
    }

    /**
     * Parses a user-entered dollar string (e.g., `"12.50"`) into integer cents,
     * returning `null` if the string is blank, malformed, or negative.
     */
    fun parseDollarInputToCents(rawInput: String): Int? {
        val trimmed = rawInput.trim().removePrefix("$").trim()
        if (trimmed.isEmpty()) return null
        return try {
            val amount = BigDecimal(trimmed)
            if (amount < BigDecimal.ZERO) {
                null
            } else {
                amount.multiply(ONE_HUNDRED)
                    .setScale(0, RoundingMode.HALF_UP)
                    .intValueExact()
            }
        } catch (_: NumberFormatException) {
            null
        } catch (_: ArithmeticException) {
            null
        }
    }
}
