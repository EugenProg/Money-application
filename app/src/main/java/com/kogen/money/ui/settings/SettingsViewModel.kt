package com.kogen.money.ui.settings

import com.kogen.androidarc.mvi.BaseMviViewModel
import com.kogen.money.R
import com.kogen.money.data.AuthRepository
import com.kogen.money.data.BudgetRepository
import com.kogen.money.domain.model.BudgetSettings
import com.kogen.money.ui.common.UiText
import kz.evko.kogen_di.annotations.KoGenViewModel

@KoGenViewModel
class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val budgetRepository: BudgetRepository,
) : BaseMviViewModel<SettingsAction, SettingsState, SettingsEffect>(SettingsState()) {

    init {
        val uid = authRepository.currentUserIdOrNull()
        if (uid != null) {
            launchSafely {
                budgetRepository.observeSettings(uid).collect { settings ->
                    updateState {
                        it.copy(
                            isLoading = false,
                            salaryInput = settings.monthlySalary.takeIf { amount -> amount != 0L }?.toString() ?: "",
                            weekdayInput = settings.weekdayAmount.takeIf { amount -> amount != 0L }?.toString() ?: "",
                            saturdayInput = settings.saturdayAmount.takeIf { amount -> amount != 0L }?.toString() ?: "",
                            sundayInput = settings.sundayAmount.takeIf { amount -> amount != 0L }?.toString() ?: "",
                        )
                    }
                }
            }
        }
    }

    override fun handleAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.SalaryChanged -> updateState { it.copy(salaryInput = action.value.filterDigits()) }
            is SettingsAction.WeekdayChanged -> updateState { it.copy(weekdayInput = action.value.filterDigits()) }
            is SettingsAction.SaturdayChanged -> updateState { it.copy(saturdayInput = action.value.filterDigits()) }
            is SettingsAction.SundayChanged -> updateState { it.copy(sundayInput = action.value.filterDigits()) }
            SettingsAction.Save -> save()
            is SettingsAction.SignOut -> launchSafely { authRepository.signOut(action.context) }
        }
    }

    private fun save() {
        val uid = authRepository.currentUserIdOrNull() ?: return
        val settings = BudgetSettings(
            monthlySalary = state.value.salaryInput.toLongOrNull() ?: 0,
            weekdayAmount = state.value.weekdayInput.toLongOrNull() ?: 0,
            saturdayAmount = state.value.saturdayInput.toLongOrNull() ?: 0,
            sundayAmount = state.value.sundayInput.toLongOrNull() ?: 0,
        )
        updateState { it.copy(isSaving = true) }
        wrappedRequest(
            call = { budgetRepository.saveSettings(uid, settings) },
            onSuccess = { emitEffect(SettingsEffect.ShowMessage(UiText.Resource(R.string.settings_saved))) },
            onError = { emitEffect(SettingsEffect.ShowMessage(UiText.Resource(R.string.settings_save_error))) },
            onFinal = { updateState { it.copy(isSaving = false) } },
        )
    }

    private fun String.filterDigits(): String = filter { it.isDigit() }
}
