package com.example.ui.state

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.StudentExpenseApp
import com.example.data.local.TransactionEntity
import com.example.data.model.Category
import com.example.data.model.ThemeMode
import com.example.data.model.TransactionType
import com.example.data.repository.ExpenseRepository
import com.example.ui.util.YearMonthKey
import com.example.ui.util.dateMillisToYearMonthKey
import com.example.ui.util.daysElapsedInMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(
    private val repository: ExpenseRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val selectedMonthFlow = MutableStateFlow(
        YearMonthKey.fromStorageKey(savedStateHandle.get<String>(KEY_SELECTED_MONTH))
    )
    private val filterCategoryFlow = MutableStateFlow<Category?>(null)

    private val monthlyTransactionsFlow = selectedMonthFlow.flatMapLatest { month ->
        repository.observeTransactions(month)
    }

    private val monthlyBudgetFlow = selectedMonthFlow.flatMapLatest { month ->
        repository.observeBudgetLimit(month)
    }

    private val themeModeFlow = repository.observeThemeMode()

    val uiState: StateFlow<ExpenseUiState> = combine(
        selectedMonthFlow,
        monthlyTransactionsFlow,
        monthlyBudgetFlow,
        filterCategoryFlow,
        themeModeFlow
    ) { month, transactions, budgetLimit, filterCategory, themeMode ->
        var totalIncome = 0L
        var totalExpense = 0L
        val expenseByCat = mutableMapOf<Category, Long>()
        val countByCat = mutableMapOf<Category, Int>()

        for (tx in transactions) {
            if (tx.type == TransactionType.INCOME) {
                totalIncome += tx.amount
            } else {
                totalExpense += tx.amount
                val cat = Category.fromKey(tx.categoryKey)
                expenseByCat[cat] = (expenseByCat[cat] ?: 0L) + tx.amount
                countByCat[cat] = (countByCat[cat] ?: 0) + 1
            }
        }

        val stats = Category.expenseCategories
            .map { cat ->
                val catAmount = expenseByCat[cat] ?: 0L
                val pct = if (totalExpense > 0L) {
                    (catAmount.toDouble() / totalExpense.toDouble() * 100.0).toFloat()
                } else {
                    0f
                }
                CategoryStat(
                    category = cat,
                    amount = catAmount,
                    percentage = pct,
                    transactionCount = countByCat[cat] ?: 0
                )
            }
            .sortedWith(compareByDescending<CategoryStat> { it.amount }.thenBy { it.category.ordinal })

        val elapsed = daysElapsedInMonth(month).coerceAtLeast(1)
        val avgPerDay = if (totalExpense > 0L) totalExpense / elapsed else 0L
        val topCategory = stats.firstOrNull { it.amount > 0L }

        ExpenseUiState(
            selectedMonth = month,
            isCurrentMonth = month == YearMonthKey.current(),
            transactions = transactions,
            filteredCategory = filterCategory,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            balance = totalIncome - totalExpense,
            budgetSummary = BudgetSummary.compute(budgetLimit, totalExpense),
            categoryStats = stats,
            averageExpensePerDay = avgPerDay,
            topCategory = topCategory,
            themeMode = themeMode,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpenseUiState(selectedMonth = selectedMonthFlow.value)
    )

    fun previousMonth() {
        updateSelectedMonth(selectedMonthFlow.value.previous())
    }

    fun nextMonth() {
        updateSelectedMonth(selectedMonthFlow.value.next())
    }

    fun jumpToCurrentMonth() {
        updateSelectedMonth(YearMonthKey.current())
    }

    fun setCategoryFilter(category: Category?) {
        filterCategoryFlow.value = category
    }

    fun saveTransaction(
        existingId: Long?,
        type: TransactionType,
        amount: Long,
        category: Category,
        dateMillis: Long,
        note: String,
        onComplete: (isUpdate: Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val trimmedNote = note.trim()
            if (existingId != null && existingId > 0L) {
                repository.updateTransaction(
                    TransactionEntity(
                        id = existingId,
                        type = type,
                        amount = amount,
                        categoryKey = category.key,
                        dateMillis = dateMillis,
                        note = trimmedNote
                    )
                )
            } else {
                repository.insertTransaction(
                    TransactionEntity(
                        type = type,
                        amount = amount,
                        categoryKey = category.key,
                        dateMillis = dateMillis,
                        note = trimmedNote
                    )
                )
            }
            // Automatically show the month of the saved transaction if user picked another month
            val savedMonth = dateMillisToYearMonthKey(dateMillis)
            if (savedMonth != selectedMonthFlow.value) {
                updateSelectedMonth(savedMonth)
            }
            onComplete(existingId != null && existingId > 0L)
        }
    }

    fun deleteTransaction(id: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteTransactionById(id)
            onComplete()
        }
    }

    fun saveBudgetLimit(
        limitAmount: Long,
        applyAsDefault: Boolean,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveBudgetLimit(
                month = selectedMonthFlow.value,
                limitAmount = limitAmount,
                applyAsDefault = applyAsDefault
            )
            onComplete()
        }
    }

    fun clearBudgetLimit(clearDefaultToo: Boolean, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.clearBudgetLimit(
                month = selectedMonthFlow.value,
                clearDefaultToo = clearDefaultToo
            )
            onComplete()
        }
    }

    fun toggleThemeMode(currentlyDark: Boolean) {
        val nextMode = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        viewModelScope.launch {
            repository.setThemeMode(nextMode)
        }
    }

    private fun updateSelectedMonth(month: YearMonthKey) {
        selectedMonthFlow.value = month
        filterCategoryFlow.value = null
        savedStateHandle[KEY_SELECTED_MONTH] = month.storageKey
    }

    companion object {
        private const val KEY_SELECTED_MONTH = "selected_month"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as StudentExpenseApp
                val savedStateHandle = createSavedStateHandle()
                ExpenseViewModel(
                    repository = app.container.expenseRepository,
                    savedStateHandle = savedStateHandle
                )
            }
        }
    }
}
