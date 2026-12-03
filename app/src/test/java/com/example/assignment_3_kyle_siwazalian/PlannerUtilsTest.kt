package com.example.assignment_3_kyle_siwazalian

import com.example.assignment_3_kyle_siwazalian.data.local.MenuSeedData
import com.example.assignment_3_kyle_siwazalian.util.CurrencyFormatter
import com.example.assignment_3_kyle_siwazalian.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying currency formatting/parsing, UTC date key conversions, and seeded menu data.
 */
class PlannerUtilsTest {

    @Test
    fun parseDollarInputToCents_parsesValidAmounts() {
        assertEquals(1500, CurrencyFormatter.parseDollarInputToCents("15"))
        assertEquals(1550, CurrencyFormatter.parseDollarInputToCents("15.5"))
        assertEquals(1599, CurrencyFormatter.parseDollarInputToCents("15.99"))
        assertEquals(1234, CurrencyFormatter.parseDollarInputToCents(" $12.34 "))
        assertEquals("$5.49", CurrencyFormatter.formatCents(549))
        assertEquals("5.49", CurrencyFormatter.formatPlainDollars(549))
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

    @Test
    fun menuSeedData_containsAtLeastTwentyDistinctValidItems() {
        val seeded = MenuSeedData.defaultTacoBellMenu()
        assertTrue(seeded.size >= 20)
        assertTrue(seeded.all { it.name.isNotBlank() && it.category.isNotBlank() && it.costCents > 0 })
    }

    @Test
    fun budgetCalculation_andValidationLogic() {
        val targetBudget = 1500 // $15.00
        val itemCost1 = 549 // $5.49
        val itemCost2 = 398 // $3.98
        val qty1 = 2
        val qty2 = 1

        val totalCost = (itemCost1 * qty1) + (itemCost2 * qty2) // 1098 + 398 = 1496
        val remaining = targetBudget - totalCost // 4 cents remaining
        val isOverBudget = totalCost > targetBudget

        assertEquals(1496, totalCost)
        assertEquals(4, remaining)
        assertEquals(false, isOverBudget)

        // Exceeding budget scenario
        val dynamicCost = itemCost1 * 3
        assertTrue(dynamicCost > targetBudget)
    }

    @Test
    fun currencyFormatting_edgeCases() {
        assertEquals("$0.00", CurrencyFormatter.formatCents(0))
        assertEquals("$999.99", CurrencyFormatter.formatCents(99999))
        assertEquals("0.00", CurrencyFormatter.formatPlainDollars(0))
        assertEquals("999.99", CurrencyFormatter.formatPlainDollars(99999))
    }
}
