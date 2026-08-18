package com.kogen.money.ui.home

import com.kogen.androidarc.mvi.BaseMviViewModel
import com.kogen.money.R
import com.kogen.money.data.AuthRepository
import com.kogen.money.data.BudgetRepository
import com.kogen.money.domain.BudgetCalculator
import com.kogen.money.ui.common.UiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kz.evko.kogen_di.annotations.KoGenViewModel
import java.time.LocalDate
import java.time.YearMonth

@KoGenViewModel
class HomeViewModel(
    private val authRepository: AuthRepository,
    private val budgetRepository: BudgetRepository,
) : BaseMviViewModel<HomeAction, HomeState, HomeEffect>(HomeState()) {

    private var observeJob: Job? = null

    init {
        observeToday()
    }

    override fun handleAction(action: HomeAction) {
        when (action) {
            // Экран мог провисеть открытым через полночь (смена дня, а 1-го числа — и месяца) —
            // без новой записи в Firestore подписка сама не узнает, что "сегодня" изменилось,
            // поэтому пересчитываем при каждом возврате экрана на передний план.
            HomeAction.Refresh -> observeToday()
            HomeAction.OpenAddExpense -> updateState {
                it.copy(isAddExpenseSheetVisible = true, amountInput = "", noteInput = "")
            }
            HomeAction.DismissAddExpense -> updateState { it.copy(isAddExpenseSheetVisible = false) }
            is HomeAction.AmountChanged -> updateState {
                it.copy(amountInput = action.value.filter { char -> char.isDigit() })
            }
            is HomeAction.NoteChanged -> updateState { it.copy(noteInput = action.value) }
            HomeAction.ConfirmAddExpense -> confirmAddExpense()
            is HomeAction.DeleteExpense -> deleteExpense(action.expenseId)
        }
    }

    /** Отменяет предыдущую подписку и переподписывается на "сейчас" — см. доку [wrappedRequest]. */
    private fun observeToday() {
        val uid = authRepository.currentUserIdOrNull() ?: return
        observeJob?.cancel()
        observeJob = wrappedRequest(
            call = {
                val yearMonth = YearMonth.now()
                combine(
                    budgetRepository.observeSettings(uid),
                    budgetRepository.observeExpenses(uid, yearMonth),
                ) { settings, expenses -> settings to expenses }
                    .collect { (settings, expenses) ->
                        val today = LocalDate.now()
                        updateState {
                            it.copy(
                                isLoading = false,
                                today = today,
                                dailyLimit = BudgetCalculator.dailyLimit(settings, today),
                                spentToday = BudgetCalculator.spentOn(expenses, today),
                                todayExpenses = expenses
                                    .filter { expense -> expense.localDate() == today }
                                    .sortedByDescending { expense -> expense.timestampMillis },
                                monthlyBudget = BudgetCalculator.monthlyBudget(settings),
                                spentThisMonth = expenses.sumOf { expense -> expense.amount },
                                idealSpentToDate = BudgetCalculator.idealSpentToDate(settings, today),
                                sumOfDailyLimits = BudgetCalculator.sumOfDailyLimits(settings, yearMonth),
                            )
                        }
                    }
            },
        )
    }

    private fun confirmAddExpense() {
        val uid = authRepository.currentUserIdOrNull() ?: return
        val amount = state.value.amountInput.toLongOrNull()
        if (amount == null || amount <= 0) {
            emitEffect(HomeEffect.ShowMessage(UiText.Resource(R.string.home_error_enter_amount)))
            return
        }
        val note = state.value.noteInput
        updateState { it.copy(isAddExpenseSheetVisible = false) }
        wrappedRequest(
            call = { budgetRepository.addExpense(uid, amount, note) },
            onError = { emitEffect(HomeEffect.ShowMessage(UiText.Resource(R.string.home_error_save_expense))) },
        )
    }

    private fun deleteExpense(expenseId: String) {
        val uid = authRepository.currentUserIdOrNull() ?: return
        wrappedRequest(
            call = { budgetRepository.deleteExpense(uid, expenseId) },
            onError = { emitEffect(HomeEffect.ShowMessage(UiText.Resource(R.string.home_error_delete_expense))) },
        )
    }
}
