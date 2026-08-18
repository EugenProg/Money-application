package com.kogen.money.ui.statistics

import com.kogen.androidarc.mvi.UiAction
import com.kogen.androidarc.mvi.UiEffect
import com.kogen.androidarc.mvi.UiState
import com.kogen.money.domain.BudgetCalculator
import com.kogen.money.domain.model.BudgetStatus
import com.kogen.money.domain.model.Expense
import java.time.LocalDate
import java.time.YearMonth

sealed interface StatisticsAction : UiAction {
    data object PreviousMonth : StatisticsAction
    data object NextMonth : StatisticsAction
    data class SelectDay(val date: LocalDate) : StatisticsAction
    data object DismissDay : StatisticsAction
}

data class StatisticsState(
    val isLoading: Boolean = true,
    val yearMonth: YearMonth = YearMonth.now(),
    val monthlyBudget: Long = 0,
    val spentThisMonth: Long = 0,
    val daySummaries: List<BudgetCalculator.DaySummary> = emptyList(),
    val expensesByDay: Map<LocalDate, List<Expense>> = emptyMap(),
    val selectedDay: LocalDate? = null,
) : UiState {
    val monthlyRemaining: Long get() = monthlyBudget - spentThisMonth
    val monthlyStatus: BudgetStatus get() = BudgetCalculator.statusFor(spentThisMonth, monthlyBudget)
    val selectedDayExpenses: List<Expense> get() = selectedDay?.let { expensesByDay[it] }.orEmpty()
}

/** У этого экрана нет side-эффектов — вся навигация здесь чисто внутриэкранная (смена месяца/дня). */
sealed interface StatisticsEffect : UiEffect
