package com.kogen.money.ui.root

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.kogen.money.ui.common.AppTab
import com.kogen.money.ui.common.BudgetBottomBar
import com.kogen.money.ui.home.HomeContainer
import com.kogen.money.ui.settings.SettingsContainer
import com.kogen.money.ui.statistics.StatisticsContainer

/**
 * Home/Settings/Statistics — три равноправные вкладки одного экрана: ни одна никуда дальше не
 * проваливается, своего back-стека внутри у них нет. Так что отдельный NavController/граф им не
 * нужен — это была бы навигация ради навигации. Один общий Scaffold с одним боттом-баром,
 * вкладка переключается напрямую состоянием.
 */
@Composable
fun BudgetAppScaffold() {
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }

    // Системный back с любой вкладки — сначала на Home, а не сразу закрыть приложение.
    BackHandler(enabled = selectedTab != AppTab.HOME) {
        selectedTab = AppTab.HOME
    }

    Scaffold(
        // Тут нет topBar — сам статус-бар отдаём каждому внутреннему экрану (у него свой
        // TopAppBar, который уже сам себя от него отступает). NavigationBar внизу тоже сам
        // отступает от системной панели навигации, дублировать не нужно.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            BudgetBottomBar(
                current = selectedTab,
                onHomeClick = { selectedTab = AppTab.HOME },
                onStatisticsClick = { selectedTab = AppTab.STATISTICS },
                onSettingsClick = { selectedTab = AppTab.SETTINGS },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                AppTab.HOME -> HomeContainer()
                AppTab.STATISTICS -> StatisticsContainer()
                AppTab.SETTINGS -> SettingsContainer()
            }
        }
    }
}
