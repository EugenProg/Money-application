package com.kogen.money.ui.statistics

import com.kogen.androidarc.mvi.BaseMviViewModel
import com.kogen.money.data.AuthRepository
import com.kogen.money.data.BudgetRepository
import com.kogen.money.domain.BudgetCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kz.evko.kogen_di.annotations.KoGenViewModel
import java.time.YearMonth

@KoGenViewModel
class StatisticsViewModel(
    private val authRepository: AuthRepository,
    private val budgetRepository: BudgetRepository,
) : BaseMviViewModel<StatisticsAction, StatisticsState, StatisticsEffect>(StatisticsState()) {

    private var observeJob: Job? = null

    init {
        observeMonth(YearMonth.now())
    }

    override fun handleAction(action: StatisticsAction) {
        when (action) {
            StatisticsAction.PreviousMonth -> observeMonth(state.value.yearMonth.minusMonths(1))
            StatisticsAction.NextMonth -> observeMonth(state.value.yearMonth.plusMonths(1))
            is StatisticsAction.SelectDay -> updateState { it.copy(selectedDay = action.date) }
            StatisticsAction.DismissDay -> updateState { it.copy(selectedDay = null) }
        }
    }

    /** Отменяет предыдущую подписку и переподписывается на новый месяц — см. доку [wrappedRequest]. */
    private fun observeMonth(yearMonth: YearMonth) {
        observeJob?.cancel()
        val uid = authRepository.currentUserIdOrNull() ?: return
        updateState { it.copy(isLoading = true, yearMonth = yearMonth, selectedDay = null) }
        observeJob = wrappedRequest(
            call = {
                combine(
                    budgetRepository.observeSettings(uid),
                    budgetRepository.observeExpenses(uid, yearMonth),
                ) { settings, expenses -> settings to expenses }
                    .collect { (settings, expenses) ->
                        updateState {
                            it.copy(
                                isLoading = false,
                                monthlyBudget = BudgetCalculator.monthlyBudget(settings),
                                spentThisMonth = expenses.sumOf { expense -> expense.amount },
                                daySummaries = BudgetCalculator.daySummaries(settings, expenses, yearMonth),
                                expensesByDay = expenses.groupBy { expense -> expense.localDate() },
                            )
                        }
                    }
            },
        )
    }
}
