package com.kogen.money.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.kogen.money.R

/**
 * Специально НЕ используем dynamicColor (Material You, палитра из обоев телефона) — на части
 * прошивок он даёт плохой контраст текст/фон (тёмный фон + тёмный текст). Вместо этого — полностью
 * явная, стандартная базовая M3-палитра: у каждой role есть свой on-role с гарантированным
 * контрастом, ничего не остаётся на волю дефолтов.
 */
@Composable
private fun moneyDarkColorScheme(): ColorScheme = darkColorScheme(
    primary = colorResource(R.color.palette_purple_80),
    onPrimary = colorResource(R.color.on_primary_dark),
    secondary = colorResource(R.color.palette_purple_grey_80),
    onSecondary = colorResource(R.color.on_secondary_dark),
    tertiary = colorResource(R.color.palette_pink_80),
    onTertiary = colorResource(R.color.on_tertiary_dark),
    background = colorResource(R.color.background_dark),
    onBackground = colorResource(R.color.on_background_dark),
    surface = colorResource(R.color.surface_dark),
    onSurface = colorResource(R.color.on_surface_dark),
    error = colorResource(R.color.error_dark),
    onError = colorResource(R.color.on_error_dark),
)

@Composable
private fun moneyLightColorScheme(): ColorScheme = lightColorScheme(
    primary = colorResource(R.color.palette_purple_40),
    onPrimary = colorResource(R.color.on_primary_light),
    secondary = colorResource(R.color.palette_purple_grey_40),
    onSecondary = colorResource(R.color.on_secondary_light),
    tertiary = colorResource(R.color.palette_pink_40),
    onTertiary = colorResource(R.color.on_tertiary_light),
    background = colorResource(R.color.background_light),
    onBackground = colorResource(R.color.on_background_light),
    surface = colorResource(R.color.surface_light),
    onSurface = colorResource(R.color.on_surface_light),
    error = colorResource(R.color.error_light),
    onError = colorResource(R.color.on_error_light),
)

@Composable
fun MoneyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) moneyDarkColorScheme() else moneyLightColorScheme()
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
