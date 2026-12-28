package com.example

import com.example.ui.state.BudgetAlertLevel
import com.example.ui.state.BudgetSummary
import com.example.ui.util.YearMonthKey
import com.example.ui.util.formatVnd
import com.example.ui.util.formatVndWithSign
import com.example.ui.util.parsePositiveIntegerAmount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun formatVnd_matchesVietnameseStyle() {
        assertEquals("0 ₫", formatVnd(0L))
        assertEquals("50.000 ₫", formatVnd(50_000L))
        assertEquals("1.000.000 ₫", formatVnd(1_000_000L))
        assertEquals("-250.000 ₫", formatVnd(-250_000L))
        assertEquals("+1.500.000 ₫", formatVndWithSign(1_500_000L, isIncome = true))
        assertEquals("-35.000 ₫", formatVndWithSign(35_000L, isIncome = false))
    }

    @Test
    fun parsePositiveIntegerAmount_acceptsOnlyPositiveIntegers() {
        assertEquals(50_000L, parsePositiveIntegerAmount("50000"))
        assertNull(parsePositiveIntegerAmount(""))
        assertNull(parsePositiveIntegerAmount("0"))
        assertNull(parsePositiveIntegerAmount("-1000"))
        assertNull(parsePositiveIntegerAmount("12.5"))
        assertNull(parsePositiveIntegerAmount("50,000"))
        assertNull(parsePositiveIntegerAmount("abc"))
    }

    @Test
    fun budgetSummary_triggersCorrectAlertLevels() {
        val none = BudgetSummary.compute(limitAmount = null, spentAmount = 500_000L)
        assertEquals(BudgetAlertLevel.NONE, none.alertLevel)

        val safe = BudgetSummary.compute(limitAmount = 1_000_000L, spentAmount = 799_999L)
        assertEquals(BudgetAlertLevel.SAFE, safe.alertLevel)

        val warningExact80 = BudgetSummary.compute(limitAmount = 1_000_000L, spentAmount = 800_000L)
        assertEquals(BudgetAlertLevel.WARNING_80, warningExact80.alertLevel)
        assertEquals(80, warningExact80.usagePercent)

        val warningAt100 = BudgetSummary.compute(limitAmount = 1_000_000L, spentAmount = 1_000_000L)
        assertEquals(BudgetAlertLevel.WARNING_80, warningAt100.alertLevel)

        val exceeded = BudgetSummary.compute(limitAmount = 1_000_000L, spentAmount = 1_000_001L)
        assertEquals(BudgetAlertLevel.EXCEEDED, exceeded.alertLevel)
        assertEquals(-1L, exceeded.remainingAmount)
    }

    @Test
    fun yearMonthKey_wrapsAcrossYears() {
        assertEquals(YearMonthKey(2025, 12), YearMonthKey(2026, 1).previous())
        assertEquals(YearMonthKey(2027, 1), YearMonthKey(2026, 12).next())
        assertEquals("2026-04", YearMonthKey(2026, 4).storageKey)
    }

    @Test
    fun categories_areSeparatedByTransactionType() {
        val income = com.example.data.model.Category.forType(com.example.data.model.TransactionType.INCOME)
        val expense = com.example.data.model.Category.forType(com.example.data.model.TransactionType.EXPENSE)

        assertEquals(
            listOf(
                com.example.data.model.Category.FAMILY_SUPPORT,
                com.example.data.model.Category.PART_TIME_JOB,
                com.example.data.model.Category.SCHOLARSHIP,
                com.example.data.model.Category.OTHER
            ),
            income
        )
        assertEquals(
            listOf(
                com.example.data.model.Category.FOOD,
                com.example.data.model.Category.TRANSPORT,
                com.example.data.model.Category.STUDY,
                com.example.data.model.Category.HOUSING,
                com.example.data.model.Category.ENTERTAINMENT,
                com.example.data.model.Category.OTHER
            ),
            expense
        )
        // Existing stored keys still resolve cleanly without data loss
        assertEquals(com.example.data.model.Category.FOOD, com.example.data.model.Category.fromKey("FOOD"))
        assertEquals(com.example.data.model.Category.SCHOLARSHIP, com.example.data.model.Category.fromKey("SCHOLARSHIP"))
    }
}
