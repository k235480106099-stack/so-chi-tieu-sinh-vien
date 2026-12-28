package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query(
        """
        SELECT * FROM transactions
        WHERE dateMillis >= :startMillis AND dateMillis < :endMillis
        ORDER BY dateMillis DESC, createdAt DESC, id DESC
        """
    )
    fun observeTransactionsInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(entity: TransactionEntity): Long

    @Update
    suspend fun updateTransaction(entity: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(entity: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long)

    @Query("SELECT * FROM monthly_budgets WHERE yearMonthKey = :key LIMIT 1")
    fun observeBudgetForKey(key: String): Flow<BudgetEntity?>

    @Query("SELECT * FROM monthly_budgets WHERE yearMonthKey IN (:monthKey, :defaultKey)")
    fun observeEffectiveBudgets(
        monthKey: String,
        defaultKey: String = BudgetEntity.DEFAULT_KEY
    ): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity)

    @Query("DELETE FROM monthly_budgets WHERE yearMonthKey = :key")
    suspend fun deleteBudgetForKey(key: String)

    @Query("SELECT value FROM app_settings WHERE `key` = :key LIMIT 1")
    fun observeSetting(key: String): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetting(setting: AppSettingEntity)
}
