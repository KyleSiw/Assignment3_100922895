package com.example.assignment_3_kyle_siwazalian

import com.example.assignment_3_kyle_siwazalian.util.CurrencyFormatter
import com.example.assignment_3_kyle_siwazalian.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Unit tests verifying currency parsing/formatting and UTC date key conversions.
 */
class PlannerUtilsTest {

    @Test
    fun parseDollarInputToCents_parsesValidAmounts() {
        assertEquals(1500, CurrencyFormatter.parseDollarInputToCents("15"))
        assertEquals(1550, CurrencyFormatter.parseDollarInputToCents("15.5"))
        assertEquals(1599, CurrencyFormatter.parseDollarInputToCents("15.99"))
        assertEquals(1234, CurrencyFormatter.parseDollarInputToCents(" $12.34 "))
        assertEquals("$5.49", CurrencyFormatter.formatCents(549))
    }

    @Test
    fun parseDollarInputToCents_rejectsInvalidOrNegativeAmounts() {
        assertNull(CurrencyFormatter.parseDollarInputToCents(""))
        assertNull(CurrencyFormatter.parseDollarInputToCents("-5.00"))
        assertNull(CurrencyFormatter.parseDollarInputToCents("abc"))
    }

    @Test
    fun dateKey_roundTripsUtcMillisWithoutTimezoneShift() {
        val originalKey = "2026-12-02"
        val utcMillis = DateUtils.dateKeyToUtcMillis(originalKey)!!
        assertEquals(originalKey, DateUtils.utcMillisToDateKey(utcMillis))
        assertEquals("Dec 2, 2026", DateUtils.formatDisplayDate(originalKey))
    }
}
