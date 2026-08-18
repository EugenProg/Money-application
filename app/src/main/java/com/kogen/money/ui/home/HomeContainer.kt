package com.kogen.money.ui.home

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kogen.androidarc.ui.ScreenContainerWrapper
import com.kogen.money.di.koGenViewModel

/** Одна из трёх равноправных вкладок [com.kogen.money.ui.root.BudgetAppScaffold] — без своего
 * back-стека внутри, поэтому не часть навигационного графа, обычный composable. */
@Composable
internal fun HomeContainer() {
    val context = LocalContext.current
    val viewModel = koGenViewModel<HomeViewModel>()

    // Экран может простоять открытым (или просто в фоне) и пережить смену дня/месяца —
    // на каждый возврат на передний план просим ViewModel пересчитать "сегодня" заново.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.dispatch(HomeAction.Refresh)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    ScreenContainerWrapper(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                is HomeEffect.ShowMessage -> Toast.makeText(context, effect.message.asString(context), Toast.LENGTH_SHORT).show()
            }
        },
        screenContent = { state, action -> HomeScreen(state = state, action = action) },
    )
}
