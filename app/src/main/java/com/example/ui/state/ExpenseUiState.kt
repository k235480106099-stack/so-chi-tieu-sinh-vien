package com.example.ui.state

import com.example.data.local.TransactionEntity
import com.example.data.model.Category
import com.example.data.model.ThemeMode
import com.example.ui.util.YearMonthKey

enum class BudgetAlertLevel {
    NONE,
    SAFE,
    WARNING_80,
    EXCEEDED
}

data class BudgetSummary(
    val limitAmount: Long? = null,
    val spentAmount: Long = 0L,
    val alertLevel: BudgetAlertLevel = BudgetAlertLevel.NONE,
    val usagePercent: Int = 0,
    val progressFraction: Float = 0f,
    val remainingAmount: Long = 0L
) {
    companion object {
        fun compute(limitAmount: Long?, spentAmount: Long): BudgetSummary {
            if (limitAmount == null || limitAmount <= 0L) {
                return BudgetSummary(limitAmount = null, spentAmount = spentAmount)
            }
            val ratio = spentAmount.toDouble() / limitAmount.toDouble()
            val percent = (ratio * 100.0).toInt()
            val level = when {
                spentAmount > limitAmount -> BudgetAlertLevel.EXCEEDED
                spentAmount * 100L >= limitAmount * 80L -> BudgetAlertLevel.WARNING_80
                else -> BudgetAlertLevel.SAFE
            }
            return BudgetSummary(
                limitAmount = limitAmount,
                spentAmount = spentAmount,
                alertLevel = level,
                usagePercent = percent,
                progressFraction = ratio.toFloat().coerceIn(0f, 1f),
                remainingAmount = limitAmount - spentAmount
            )
        }
    }
}

data class CategoryStat(
    val category: Category,
    val amount: Long,
    val percentage: Float,
    val transactionCount: Int
)

data class DateTransactionGroup(
    val dateMillis: Long,
    val items: List<TransactionEntity>
)

data class ExpenseUiState(
    val selectedMonth: YearMonthKey = YearMonthKey.current(),
    val isCurrentMonth: Boolean = true,
    val transactions: List<TransactionEntity> = emptyList(),
    val filteredCategory: Category? = null,
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val balance: Long = 0L,
    val budgetSummary: BudgetSummary = BudgetSummary(),
    val categoryStats: List<CategoryStat> = emptyList(),
    val averageExpensePerDay: Long = 0L,
    val topCategory: CategoryStat? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isLoaded: Boolean = false
) {
    val visibleTransactions: List<TransactionEntity>
        get() = if (filteredCategory == null) {
            transactions
        } else {
            transactions.filter { it.categoryKey == filteredCategory.key }
        }

    val groupedTransactions: List<DateTransactionGroup>
        get() = visibleTransactions
            .groupBy { it.dateMillis }
            .entries
            .sortedByDescending { it.key }
            .map { DateTransactionGroup(dateMillis = it.key, items = it.value) }
}
