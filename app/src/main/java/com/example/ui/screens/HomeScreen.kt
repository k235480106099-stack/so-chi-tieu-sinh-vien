package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.model.Category
import com.example.ui.components.BudgetStatusCard
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.MonthSwitcher
import com.example.ui.components.SummaryHeroCard
import com.example.ui.components.TransactionRow
import com.example.ui.state.ExpenseUiState
import com.example.ui.util.formatDateHeading

@Composable
fun HomeScreen(
    uiState: ExpenseUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToCurrentMonth: () -> Unit,
    onSelectCategoryFilter: (Category?) -> Unit,
    onEditBudget: () -> Unit,
    onAddTransaction: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val grouped = uiState.groupedTransactions

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .testTag("home_transaction_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "month_switcher") {
                MonthSwitcher(
                    selectedMonth = uiState.selectedMonth,
                    isCurrentMonth = uiState.isCurrentMonth,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onJumpToCurrentMonth = onJumpToCurrentMonth
                )
            }

            item(key = "hero_summary") {
                SummaryHeroCard(
                    balance = uiState.balance,
                    totalIncome = uiState.totalIncome,
                    totalExpense = uiState.totalExpense,
                    transactionCount = uiState.transactions.size
                )
            }

            item(key = "budget_card") {
                BudgetStatusCard(
                    summary = uiState.budgetSummary,
                    onEditBudget = onEditBudget
                )
            }

            item(key = "recent_header") {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.label_recent_transactions),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.label_transaction_count, uiState.visibleTransactions.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (uiState.transactions.isNotEmpty()) {
                item(key = "filter_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.filteredCategory == null,
                            onClick = { onSelectCategoryFilter(null) },
                            label = { Text(text = stringResource(R.string.label_filter_all)) },
                            modifier = Modifier.testTag("filter_chip_all")
                        )
                        Category.entries.forEach { category ->
                            val selected = uiState.filteredCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onSelectCategoryFilter(if (selected) null else category)
                                },
                                label = { Text(text = stringResource(category.labelRes)) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (selected) {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        } else {
                                            category.color
                                        }
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(),
                                modifier = Modifier.testTag("filter_chip_${category.key.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (grouped.isEmpty()) {
                item(key = "empty_state") {
                    val isFiltered = uiState.filteredCategory != null && uiState.transactions.isNotEmpty()
                    EmptyLedgerState(
                        title = if (isFiltered) {
                            "Không có giao dịch trong danh mục này"
                        } else {
                            stringResource(R.string.label_home_empty_title)
                        },
                        description = if (isFiltered) {
                            "Hãy chọn danh mục khác hoặc xem tất cả giao dịch trong tháng."
                        } else {
                            stringResource(R.string.label_home_empty_desc)
                        },
                        actionLabel = if (isFiltered) {
                            stringResource(R.string.label_filter_all)
                        } else {
                            stringResource(R.string.action_add_transaction)
                        },
                        onActionClick = {
                            if (isFiltered) {
                                onSelectCategoryFilter(null)
                            } else {
                                onAddTransaction()
                            }
                        }
                    )
                }
            } else {
                grouped.forEach { group ->
                    item(key = "date_header_${group.dateMillis}") {
                        Text(
                            text = formatDateHeading(group.dateMillis),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                        )
                    }
                    items(
                        items = group.items,
                        key = { "tx_${it.id}" }
                    ) { tx ->
                        TransactionRow(
                            transaction = tx,
                            onEditClick = { onEditTransaction(tx) },
                            onDeleteClick = { onDeleteTransaction(tx) }
                        )
                    }
                }
            }
        }
    }
}
