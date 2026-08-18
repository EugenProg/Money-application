package com.kogen.money.ui.root

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.kogen.androidarc.ui.ScreenContainerWrapper
import com.kogen.money.di.koGenViewModel
import com.kogen.money.ui.auth.AuthAction
import com.kogen.money.ui.auth.AuthEffect
import com.kogen.money.ui.auth.AuthState
import com.kogen.money.ui.auth.AuthViewModel
import com.kogen.money.ui.auth.SignInScreen
import com.kogen.money.ui.theme.MoneyTheme

/**
 * Корень приложения: пока не понятно, есть ли сессия — крутилка; нет сессии — экран входа;
 * есть сессия — весь остальной граф навигации (Home/Settings/Statistics).
 * Специально вне сгенерированного NavHost — экран входа не часть графа с бюджетом.
 */
@Composable
fun MoneyApp() {
    val context = LocalContext.current

    MoneyTheme {
        ScreenContainerWrapper(
            viewModel = koGenViewModel<AuthViewModel>(),
            onEffect = { effect ->
                when (effect) {
                    is AuthEffect.ShowMessage -> Toast.makeText(context, effect.message.asString(context), Toast.LENGTH_SHORT).show()
                }
            },
            screenContent = { state, action -> MoneyAppContent(state = state, action = action) },
        )
    }
}

@Composable
private fun MoneyAppContent(state: AuthState, action: (AuthAction) -> Unit) {
    when {
        state.isCheckingSession -> LoadingIndicator()
        state.userId == null -> SignInScreen(
            isSigningIn = state.isSigningIn,
            error = state.error,
            onSignInClick = { activityContext -> action(AuthAction.SignIn(activityContext)) },
        )
        else -> BudgetAppScaffold()
    }
}

@Composable
private fun LoadingIndicator() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    }
}
