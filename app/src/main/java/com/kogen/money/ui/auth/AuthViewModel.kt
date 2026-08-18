package com.kogen.money.ui.auth

import android.content.Context
import com.kogen.androidarc.mvi.BaseMviViewModel
import com.kogen.money.R
import com.kogen.money.data.AuthRepository
import com.kogen.money.data.UnexpectedCredentialException
import com.kogen.money.ui.common.UiText
import kz.evko.kogen_di.annotations.KoGenViewModel

@KoGenViewModel
class AuthViewModel(
    private val authRepository: AuthRepository,
) : BaseMviViewModel<AuthAction, AuthState, AuthEffect>(AuthState()) {

    init {
        launchSafely {
            authRepository.currentUser.collect { user ->
                updateState {
                    it.copy(
                        isCheckingSession = false,
                        userId = user?.uid,
                        userDisplayName = user?.displayName,
                        isSigningIn = false,
                    )
                }
            }
        }
    }

    override fun handleAction(action: AuthAction) {
        when (action) {
            is AuthAction.SignIn -> signIn(action.context)
            is AuthAction.SignOut -> signOut(action.context)
        }
    }

    private fun signIn(context: Context) {
        updateState { it.copy(isSigningIn = true, error = null) }
        wrappedRequest(
            call = { authRepository.signInWithGoogle(context) },
            onError = { e ->
                val message = e.toUiText()
                updateState { it.copy(error = message) }
                emitEffect(AuthEffect.ShowMessage(message))
            },
            onFinal = { updateState { it.copy(isSigningIn = false) } },
        )
    }

    private fun signOut(context: Context) {
        launchSafely { authRepository.signOut(context) }
    }

    /** Кому-то из исключений есть свой понятный текст (ресурс), остальным — сообщение самого исключения. */
    private fun Throwable.toUiText(): UiText = when (this) {
        is UnexpectedCredentialException -> UiText.Resource(R.string.auth_unexpected_credential)
        else -> message?.let { UiText.Dynamic(it) } ?: UiText.Resource(R.string.auth_error_default)
    }
}
