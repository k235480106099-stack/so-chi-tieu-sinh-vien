package com.example.data.repository

import com.example.data.local.AppSettingEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.ExpenseDao
import com.example.data.local.TransactionEntity
import com.example.data.model.ThemeMode
import com.example.ui.util.YearMonthKey
import com.example.ui.util.monthRangeUtcMillis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExpenseRepository(private val dao: ExpenseDao) {

    fun observeTransactions(month: YearMonthKey): Flow<List<TransactionEntity>> {
        val (start, end) = monthRangeUtcMillis(month)
        return dao.observeTransactionsInRange(start, end)
    }

    fun observeBudgetLimit(month: YearMonthKey): Flow<Long?> {
        return dao.observeEffectiveBudgets(month.storageKey).map { rows ->
            rows.firstOrNull { it.yearMonthKey == month.storageKey }?.limitAmount
                ?: rows.firstOrNull { it.yearMonthKey == BudgetEntity.DEFAULT_KEY }?.limitAmount
        }
    }

    fun observeThemeMode(): Flow<ThemeMode> {
        return dao.observeSetting(AppSettingEntity.KEY_THEME_MODE).map { raw ->
            ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
        }
    }

    suspend fun insertTransaction(entity: TransactionEntity): Long =
        dao.insertTransaction(entity)

    suspend fun updateTransaction(entity: TransactionEntity) =
        dao.updateTransaction(entity)

    suspend fun deleteTransactionById(id: Long) =
        dao.deleteTransactionById(id)

    suspend fun saveBudgetLimit(
        month: YearMonthKey,
        limitAmount: Long,
        applyAsDefault: Boolean
    ) {
        dao.upsertBudget(BudgetEntity(yearMonthKey = month.storageKey, limitAmount = limitAmount))
        if (applyAsDefault) {
            dao.upsertBudget(
                BudgetEntity(yearMonthKey = BudgetEntity.DEFAULT_KEY, limitAmount = limitAmount)
            )
        }
    }

    suspend fun clearBudgetLimit(month: YearMonthKey, clearDefaultToo: Boolean) {
        dao.deleteBudgetForKey(month.storageKey)
        if (clearDefaultToo) {
            dao.deleteBudgetForKey(BudgetEntity.DEFAULT_KEY)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dao.upsertSetting(AppSettingEntity(AppSettingEntity.KEY_THEME_MODE, mode.name))
    }
}
