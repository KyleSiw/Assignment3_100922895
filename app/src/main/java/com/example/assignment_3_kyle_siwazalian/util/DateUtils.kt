package com.example.assignment_3_kyle_siwazalian.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Date conversion and formatting helpers for `yyyy-MM-dd` database keys and MaterialDatePicker UTC millis.
 */
object DateUtils {

    private const val ISO_DATE_PATTERN = "yyyy-MM-dd"
    private const val DISPLAY_DATE_PATTERN = "MMM d, yyyy"

    /**
     * Returns today's local date formatted as `yyyy-MM-dd`.
     */
    fun todayDateKey(): String {
        val formatter = SimpleDateFormat(ISO_DATE_PATTERN, Locale.US)
        return formatter.format(Date())
    }

    /**
     * Converts UTC midnight epoch millis from [com.google.android.material.datepicker.MaterialDatePicker]
     * into an ISO `yyyy-MM-dd` date key without local-timezone off-by-one shifts.
     */
    fun utcMillisToDateKey(utcMillis: Long): String {
        val formatter = SimpleDateFormat(ISO_DATE_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return formatter.format(Date(utcMillis))
    }

    /**
     * Converts an ISO `yyyy-MM-dd` date key into UTC midnight epoch millis for initializing
     * [com.google.android.material.datepicker.MaterialDatePicker].
     */
    fun dateKeyToUtcMillis(dateKey: String): Long? {
        val formatter = SimpleDateFormat(ISO_DATE_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }
        return runCatching { formatter.parse(dateKey)?.time }.getOrNull()
    }

    /**
     * Formats an ISO `yyyy-MM-dd` date key for display (e.g., `Dec 2, 2026`).
     */
    fun formatDisplayDate(dateKey: String): String {
        val parser = SimpleDateFormat(ISO_DATE_PATTERN, Locale.US).apply {
            isLenient = false
        }
        val displayFormatter = SimpleDateFormat(DISPLAY_DATE_PATTERN, Locale.US)
        val parsedDate = runCatching { parser.parse(dateKey) }.getOrNull() ?: return dateKey
        return displayFormatter.format(parsedDate)
    }
}
