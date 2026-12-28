package com.example.di

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.repository.ExpenseRepository

class AppContainer(context: Context) {
    private val database: AppDatabase by lazy { AppDatabase.getInstance(context) }
    val expenseRepository: ExpenseRepository by lazy { ExpenseRepository(database.expenseDao()) }
}
