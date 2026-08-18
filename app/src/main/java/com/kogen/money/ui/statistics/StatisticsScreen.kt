package com.kogen.money.ui.statistics

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kogen.money.R
import com.kogen.money.domain.BudgetCalculator
import com.kogen.money.ui.common.BudgetSummaryCard
import com.kogen.money.ui.common.StatusDot
import com.kogen.money.ui.common.formatAmount
import com.kogen.money.ui.common.rememberDateFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    state: StatisticsState,
    action: (StatisticsAction) -> Unit,
) {
    val monthFormatter = rememberDateFormatter(R.string.date_month_pattern)
    val dayFormatter = rememberDateFormatter(R.string.date_day_pattern)
    val localeTag = stringResource(R.string.app_locale_tag)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { action(StatisticsAction.PreviousMonth) }) {
                            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = stringResource(R.string.statistics_previous_month_cd))
                        }
                        Text(
                            text = state.yearMonth.format(monthFormatter).replaceFirstChar { it.uppercase() },
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                        IconButton(onClick = { action(StatisticsAction.NextMonth) }) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = stringResource(R.string.statistics_next_month_cd))
                        }
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                BudgetSummaryCard(
                    title = stringResource(R.string.statistics_month_total_title),
                    limit = state.monthlyBudget,
                    spent = state.spentThisMonth,
                    remaining = state.monthlyRemaining,
                    status = state.monthlyStatus,
                )
            }
            item {
                Text(
                    text = stringResource(R.string.statistics_by_day_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            items(state.daySummaries, key = { it.date }) { day ->
                DayRow(day = day, localeTag = localeTag, onClick = { action(StatisticsAction.SelectDay(day.date)) })
            }
        }
    }

    val selectedDay = state.selectedDay
    if (selectedDay != null) {
        AlertDialog(
            onDismissRequest = { action(StatisticsAction.DismissDay) },
            confirmButton = {
                TextButton(onClick = { action(StatisticsAction.DismissDay) }) { Text(stringResource(R.string.statistics_close)) }
            },
            title = { Text(selectedDay.format(dayFormatter).replaceFirstChar { it.uppercase() }) },
            text = {
                Column {
                    if (state.selectedDayExpenses.isEmpty()) {
                        Text(stringResource(R.string.statistics_no_expenses_that_day))
                    } else {
                        state.selectedDayExpenses.forEach { expense ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Text(expense.amount.formatAmount())
                                if (expense.note.isNotBlank()) {
                                    Text(
                                        text = stringResource(R.string.expense_note_suffix_format, expense.note),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun DayRow(day: BudgetCalculator.DaySummary, localeTag: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(day.status)
                val weekday = day.date.dayOfWeek
                    .getDisplayName(TextStyle.SHORT, Locale.forLanguageTag(localeTag))
                    .replaceFirstChar { it.uppercase() }
                Text(
                    text = stringResource(R.string.statistics_day_row_format, weekday, day.date.dayOfMonth),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Text(
                text = stringResource(R.string.statistics_day_row_amounts_format, day.spent.formatAmount(), day.limit.formatAmount()),
                textAlign = TextAlign.End,
            )
        }
    }
}
