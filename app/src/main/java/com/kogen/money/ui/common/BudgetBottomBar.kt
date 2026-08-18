package com.kogen.money.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kogen.money.R

enum class AppTab { HOME, STATISTICS, SETTINGS }

/** Единый нижний таб-бар для Home/Statistics/Settings. */
@Composable
fun BudgetBottomBar(
    current: AppTab,
    onHomeClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = current == AppTab.HOME,
            onClick = onHomeClick,
            icon = { Icon(Icons.Filled.Home, contentDescription = stringResource(R.string.tab_home)) },
            label = { Text(stringResource(R.string.tab_home)) },
        )
        NavigationBarItem(
            selected = current == AppTab.STATISTICS,
            onClick = onStatisticsClick,
            icon = { Icon(Icons.Filled.DateRange, contentDescription = stringResource(R.string.tab_statistics)) },
            label = { Text(stringResource(R.string.tab_statistics)) },
        )
        NavigationBarItem(
            selected = current == AppTab.SETTINGS,
            onClick = onSettingsClick,
            icon = { Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.tab_settings)) },
            label = { Text(stringResource(R.string.tab_settings)) },
        )
    }
}
