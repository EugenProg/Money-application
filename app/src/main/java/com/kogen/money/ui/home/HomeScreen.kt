package com.kogen.money.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kogen.money.R
import com.kogen.money.domain.model.Expense
import com.kogen.money.ui.common.BudgetSummaryCard
import com.kogen.money.ui.common.PaceCard
import com.kogen.money.ui.common.WarningBanner
import com.kogen.money.ui.common.formatAmount
import com.kogen.money.ui.common.rememberDateFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeState,
    action: (HomeAction) -> Unit,
) {
    val todayFormatter = rememberDateFormatter(R.string.date_today_pattern)

    Scaffold(
        // bottomBar здесь нет — он один общий, снаружи (BudgetAppScaffold). Системные отступы
        // и тут выключаем: TopAppBar сам себя отступает от статус-бара, а нижний — уже отступил
        // внешний Scaffold, дублировать не нужно (см. коммент в BudgetAppScaffold.kt).
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { TopAppBar(title = { Text(state.today.format(todayFormatter).replaceFirstChar { it.uppercase() }) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { action(HomeAction.OpenAddExpense) }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.home_add_expense_cd))
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.isDailyLimitsOverSalary) {
                item {
                    WarningBanner(
                        title = stringResource(R.string.home_daily_limits_over_salary_title),
                        message = stringResource(
                            R.string.home_daily_limits_over_salary_format,
                            state.sumOfDailyLimits.formatAmount(),
                            state.dailyLimitsOverBy.formatAmount(),
                            state.monthlyBudget.formatAmount(),
                        ),
                    )
                }
            }
            item {
                BudgetSummaryCard(
                    title = stringResource(R.string.home_today_card_title),
                    limit = state.dailyLimit,
                    spent = state.spentToday,
                    remaining = state.dailyRemaining,
                    status = state.dailyStatus,
                )
            }
            item {
                BudgetSummaryCard(
                    title = stringResource(R.string.home_month_card_title),
                    limit = state.monthlyBudget,
                    spent = state.spentThisMonth,
                    remaining = state.monthlyRemaining,
                    status = state.monthlyStatus,
                )
            }
            item {
                PaceCard(
                    actualRemaining = state.monthlyRemaining,
                    expectedRemainingToday = state.expectedRemainingToday,
                    status = state.paceStatus,
                )
            }
            item {
                Text(
                    text = stringResource(R.string.home_expenses_today_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            if (state.todayExpenses.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.home_no_expenses_today),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxSize().padding(top = 8.dp),
                    )
                }
            } else {
                items(state.todayExpenses, key = { it.id }) { expense ->
                    ExpenseRow(expense = expense, onDelete = { action(HomeAction.DeleteExpense(expense.id)) })
                }
            }
        }
    }

    if (state.isAddExpenseSheetVisible) {
        AddExpenseSheet(
            amount = state.amountInput,
            note = state.noteInput,
            onAmountChange = { action(HomeAction.AmountChanged(it)) },
            onNoteChange = { action(HomeAction.NoteChanged(it)) },
            onConfirm = { action(HomeAction.ConfirmAddExpense) },
            onDismiss = { action(HomeAction.DismissAddExpense) },
        )
    }
}

@Composable
private fun ExpenseRow(expense: Expense, onDelete: () -> Unit) {
    Card {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.padding(end = 8.dp)) {
                Text(text = expense.amount.formatAmount(), style = MaterialTheme.typography.titleMedium)
                if (expense.note.isNotBlank()) {
                    Text(text = expense.note, style = MaterialTheme.typography.bodySmall)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.home_delete_expense_cd))
            }
        }
    }
}
