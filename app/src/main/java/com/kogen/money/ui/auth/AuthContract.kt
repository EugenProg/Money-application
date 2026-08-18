package com.kogen.money.ui.auth

import android.content.Context
import com.kogen.androidarc.mvi.UiAction
import com.kogen.androidarc.mvi.UiEffect
import com.kogen.androidarc.mvi.UiState
import com.kogen.money.ui.common.UiText

sealed interface AuthAction : UiAction {
    data class SignIn(val context: Context) : AuthAction
    data class SignOut(val context: Context) : AuthAction
}

data class AuthState(
    /** true, пока не пришёл первый ответ от Firebase о наличии/отсутствии сессии. */
    val isCheckingSession: Boolean = true,
    val userId: String? = null,
    val userDisplayName: String? = null,
    val isSigningIn: Boolean = false,
    val error: UiText? = null,
) : UiState

sealed interface AuthEffect : UiEffect {
    data class ShowMessage(val message: UiText) : AuthEffect
}
