package com.example.assignment_3_kyle_siwazalian.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Formats integer cent amounts into US dollar currency strings (e.g., `$5.49`).
 */
object CurrencyFormatter {

    fun formatCents(cents: Int): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        return formatter.format(cents / 100.0)
    }
}
