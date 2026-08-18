package com.kogen.money.ui.settings

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.kogen.androidarc.ui.ScreenContainerWrapper
import com.kogen.money.di.koGenViewModel

/** Одна из трёх равноправных вкладок [com.kogen.money.ui.root.BudgetAppScaffold] — без своего
 * back-стека внутри, поэтому не часть навигационного графа, обычный composable. */
@Composable
internal fun SettingsContainer() {
    val context = LocalContext.current

    ScreenContainerWrapper(
        viewModel = koGenViewModel<SettingsViewModel>(),
        onEffect = { effect ->
            when (effect) {
                is SettingsEffect.ShowMessage -> Toast.makeText(context, effect.message.asString(context), Toast.LENGTH_SHORT).show()
            }
        },
        screenContent = { state, action -> SettingsScreen(state = state, action = action) },
    )
}
