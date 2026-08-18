package com.kogen.money.ui.home

import com.kogen.androidarc.mvi.UiAction
import com.kogen.androidarc.mvi.UiEffect
import com.kogen.androidarc.mvi.UiState
import com.kogen.money.domain.BudgetCalculator
import com.kogen.money.domain.model.BudgetStatus
import com.kogen.money.domain.model.Expense
import com.kogen.money.ui.common.UiText
import java.time.LocalDate

sealed interface HomeAction : UiAction {
    data object Refresh : HomeAction
    data object OpenAddExpense : HomeAction
    data object DismissAddExpense : HomeAction
    data class AmountChanged(val value: String) : HomeAction
    data class NoteChanged(val value: String) : HomeAction
    data object ConfirmAddExpense : HomeAction
    data class DeleteExpense(val expenseId: String) : HomeAction
}

data class HomeState(
    val isLoading: Boolean = true,
    val today: LocalDate = LocalDate.now(),
    val dailyLimit: Long = 0,
    val spentToday: Long = 0,
    val todayExpenses: List<Expense> = emptyList(),
    val monthlyBudget: Long = 0,
    val spentThisMonth: Long = 0,
    /** Сколько бы уже утекло из месячного бюджета к сегодня, если тратить ровно по графику. */
    val idealSpentToDate: Long = 0,
    /** Сумма дневных лимитов (будни/сб/вс) по всем дням этого месяца — см. [isDailyLimitsOverSalary]. */
    val sumOfDailyLimits: Long = 0,
    val isAddExpenseSheetVisible: Boolean = false,
    val amountInput: String = "",
    val noteInput: String = "",
) : UiState {
    val dailyRemaining: Long get() = dailyLimit - spentToday
    val monthlyRemaining: Long get() = monthlyBudget - spentThisMonth
    val dailyStatus: BudgetStatus get() = BudgetCalculator.statusFor(spentToday, dailyLimit)
    val monthlyStatus: BudgetStatus get() = BudgetCalculator.statusFor(spentThisMonth, monthlyBudget)

    /** Сколько по плану должно остаться от бюджета сегодня — ориентир "могу ли потратить ещё". */
    val expectedRemainingToday: Long get() = monthlyBudget - idealSpentToDate

    /** GOOD — трачу меньше графика или по нему, WARNING/OVER — уже обгоняю план. */
    val paceStatus: BudgetStatus get() = BudgetCalculator.statusFor(spentThisMonth, idealSpentToDate)

    /** Дневные лимиты этого месяца в сумме больше зарплаты — настройки не сходятся, стоит предупредить. */
    val isDailyLimitsOverSalary: Boolean get() = sumOfDailyLimits > monthlyBudget
    val dailyLimitsOverBy: Long get() = sumOfDailyLimits - monthlyBudget
}

sealed interface HomeEffect : UiEffect {
    data class ShowMessage(val message: UiText) : HomeEffect
}
