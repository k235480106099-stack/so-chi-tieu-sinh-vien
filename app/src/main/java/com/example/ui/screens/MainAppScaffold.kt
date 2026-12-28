package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.state.ExpenseUiState
import com.example.ui.state.ExpenseViewModel
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    STATS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(
    uiState: ExpenseUiState,
    viewModel: ExpenseViewModel,
    isDarkTheme: Boolean
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var showBudgetSheet by remember { mutableStateOf(false) }
    var pendingDeleteTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    // Pressing Back on Stats tab returns to Home tab
    BackHandler(enabled = currentTab == AppTab.STATS) {
        currentTab = AppTab.HOME
    }

    val showMessage: (Int) -> Unit = { resId ->
        val msg = context.getString(resId)
        coroutineScope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    NavigationRailItem(
                        selected = currentTab == AppTab.HOME,
                        onClick = { currentTab = AppTab.HOME },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == AppTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = stringResource(R.string.tab_home)
                            )
                        },
                        label = { Text(text = stringResource(R.string.tab_home)) },
                        modifier = Modifier.testTag("nav_rail_home")
                    )
                    NavigationRailItem(
                        selected = currentTab == AppTab.STATS,
                        onClick = { currentTab = AppTab.STATS },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == AppTab.STATS) Icons.Filled.PieChart else Icons.Outlined.PieChartOutline,
                                contentDescription = stringResource(R.string.tab_stats)
                            )
                        },
                        label = { Text(text = stringResource(R.string.tab_stats)) },
                        modifier = Modifier.testTag("nav_rail_stats")
                    )
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = { showBudgetSheet = true },
                                modifier = Modifier.testTag("top_bar_budget_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Savings,
                                    contentDescription = stringResource(R.string.dialog_budget_title),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { viewModel.toggleThemeMode(isDarkTheme) },
                                modifier = Modifier.testTag("top_bar_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                    contentDescription = stringResource(R.string.action_toggle_theme),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            scrolledContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                },
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            NavigationBarItem(
                                selected = currentTab == AppTab.HOME,
                                onClick = { currentTab = AppTab.HOME },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == AppTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                        contentDescription = stringResource(R.string.tab_home)
                                    )
                                },
                                label = { Text(text = stringResource(R.string.tab_home)) },
                                modifier = Modifier.testTag("nav_tab_home")
                            )
                            NavigationBarItem(
                                selected = currentTab == AppTab.STATS,
                                onClick = { currentTab = AppTab.STATS },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == AppTab.STATS) Icons.Filled.PieChart else Icons.Outlined.PieChartOutline,
                                        contentDescription = stringResource(R.string.tab_stats)
                                    )
                                },
                                label = { Text(text = stringResource(R.string.tab_stats)) },
                                modifier = Modifier.testTag("nav_tab_stats")
                            )
                        }
                    }
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = {
                            editingTransaction = null
                            showEditorSheet = true
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.action_add_transaction)
                            )
                        },
                        text = { Text(text = stringResource(R.string.action_add_transaction)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_transaction")
                    )
                },
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Crossfade(
                        targetState = currentTab,
                        label = "tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            AppTab.HOME -> HomeScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onJumpToCurrentMonth = viewModel::jumpToCurrentMonth,
                                onSelectCategoryFilter = viewModel::setCategoryFilter,
                                onEditBudget = { showBudgetSheet = true },
                                onAddTransaction = {
                                    editingTransaction = null
                                    showEditorSheet = true
                                },
                                onEditTransaction = { tx ->
                                    editingTransaction = tx
                                    showEditorSheet = true
                                },
                                onDeleteTransaction = { tx ->
                                    pendingDeleteTransaction = tx
                                }
                            )

                            AppTab.STATS -> StatsScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onJumpToCurrentMonth = viewModel::jumpToCurrentMonth,
                                onEditBudget = { showBudgetSheet = true },
                                onAddTransaction = {
                                    editingTransaction = null
                                    showEditorSheet = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditorSheet) {
        TransactionEditorSheet(
            editingTransaction = editingTransaction,
            selectedMonth = uiState.selectedMonth,
            onDismiss = {
                showEditorSheet = false
                editingTransaction = null
            },
            onSave = { existingId, type, amount, category, dateMillis, note ->
                viewModel.saveTransaction(
                    existingId = existingId,
                    type = type,
                    amount = amount,
                    category = category,
                    dateMillis = dateMillis,
                    note = note
                ) { isUpdate ->
                    showEditorSheet = false
                    editingTransaction = null
                    showMessage(if (isUpdate) R.string.snackbar_updated else R.string.snackbar_saved)
                }
            },
            onRequestDelete = { tx ->
                pendingDeleteTransaction = tx
            }
        )
    }

    if (showBudgetSheet) {
        BudgetLimitSheet(
            currentLimit = uiState.budgetSummary.limitAmount,
            monthTitle = uiState.selectedMonth.displayTitle(),
            onDismiss = { showBudgetSheet = false },
            onSave = { limitAmount, applyAsDefault ->
                viewModel.saveBudgetLimit(limitAmount, applyAsDefault) {
                    showBudgetSheet = false
                    showMessage(R.string.snackbar_budget_saved)
                }
            },
            onClear = { clearDefaultToo ->
                viewModel.clearBudgetLimit(clearDefaultToo) {
                    showBudgetSheet = false
                    showMessage(R.string.snackbar_budget_cleared)
                }
            }
        )
    }

    pendingDeleteTransaction?.let { tx ->
        ConfirmDeleteDialog(
            transaction = tx,
            onDismiss = { pendingDeleteTransaction = null },
            onConfirm = {
                viewModel.deleteTransaction(tx.id) {
                    pendingDeleteTransaction = null
                    if (editingTransaction?.id == tx.id) {
                        showEditorSheet = false
                        editingTransaction = null
                    }
                    showMessage(R.string.snackbar_deleted)
                }
            }
        )
    }
}
