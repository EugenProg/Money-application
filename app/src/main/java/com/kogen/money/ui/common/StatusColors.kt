package com.kogen.money.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.kogen.money.R
import com.kogen.money.domain.model.BudgetStatus

/** Зелёный/жёлтый/красный — единое сопоставление статуса бюджета и цвета по всему приложению. */
@Composable
fun BudgetStatus.color(): Color = when (this) {
    BudgetStatus.GOOD -> colorResource(R.color.status_good)
    BudgetStatus.WARNING -> colorResource(R.color.status_warning)
    BudgetStatus.OVER -> colorResource(R.color.status_over)
}
