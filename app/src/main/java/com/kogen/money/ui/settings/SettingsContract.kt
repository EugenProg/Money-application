package com.kogen.money.ui.settings

import android.content.Context
import com.kogen.androidarc.mvi.UiAction
import com.kogen.androidarc.mvi.UiEffect
import com.kogen.androidarc.mvi.UiState
import com.kogen.money.ui.common.UiText

sealed interface SettingsAction : UiAction {
    data class SalaryChanged(val value: String) : SettingsAction
    data class WeekdayChanged(val value: String) : SettingsAction
    data class SaturdayChanged(val value: String) : SettingsAction
    data class SundayChanged(val value: String) : SettingsAction
    data object Save : SettingsAction
    data class SignOut(val context: Context) : SettingsAction
}

data class SettingsState(
    val isLoading: Boolean = true,
    val salaryInput: String = "",
    val weekdayInput: String = "",
    val saturdayInput: String = "",
    val sundayInput: String = "",
    val isSaving: Boolean = false,
) : UiState

sealed interface SettingsEffect : UiEffect {
    data class ShowMessage(val message: UiText) : SettingsEffect
}
