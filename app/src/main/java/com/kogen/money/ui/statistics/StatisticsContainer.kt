package com.kogen.money.ui.statistics

import androidx.compose.runtime.Composable
import com.kogen.androidarc.ui.ScreenContainerWrapper
import com.kogen.money.di.koGenViewModel

/** Одна из трёх равноправных вкладок [com.kogen.money.ui.root.BudgetAppScaffold] — без своего
 * back-стека внутри, поэтому не часть навигационного графа, обычный composable. */
@Composable
internal fun StatisticsContainer() {
    ScreenContainerWrapper(
        viewModel = koGenViewModel<StatisticsViewModel>(),
        onEffect = {},
        screenContent = { state, action -> StatisticsScreen(state = state, action = action) },
    )
}
