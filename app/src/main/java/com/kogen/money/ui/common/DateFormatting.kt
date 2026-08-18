package com.kogen.money.ui.common

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.kogen.money.R
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Форматтер даты по паттерну [patternRes], в локали из R.string.app_locale_tag. */
@Composable
fun rememberDateFormatter(@StringRes patternRes: Int): DateTimeFormatter {
    val pattern = stringResource(patternRes)
    val localeTag = stringResource(R.string.app_locale_tag)
    return remember(pattern, localeTag) {
        DateTimeFormatter.ofPattern(pattern, Locale.forLanguageTag(localeTag))
    }
}
