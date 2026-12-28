package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.TransactionType

@Entity(
    tableName = "transactions",
    indices = [Index(value = ["dateMillis"])]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    val amount: Long,
    val categoryKey: String,
    val dateMillis: Long,
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "monthly_budgets")
data class BudgetEntity(
    @PrimaryKey val yearMonthKey: String,
    val limitAmount: Long
) {
    companion object {
        const val DEFAULT_KEY = "DEFAULT"
    }
}

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String
) {
    companion object {
        const val KEY_THEME_MODE = "theme_mode"
    }
}
