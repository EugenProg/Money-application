package com.kogen.money.ui.common

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Сообщение, которое ViewModel хочет показать пользователю, не трогая при этом Context/ресурсы
 * напрямую — ViewModel просто описывает ЧТО сказать (готовая строка от рантайма, например
 * текст исключения, или id ресурса + аргументы), а фактическое разрешение в String происходит
 * тут, во View-слое, у которого этот Context/Composition законно есть.
 */
sealed interface UiText {
    data class Dynamic(val text: String) : UiText
    data class Resource(@param:StringRes val resId: Int, val args: List<Any> = emptyList()) : UiText

    /** Для мест без Composition — например, показа Toast из onEffect-колбэка. */
    fun asString(context: Context): String = when (this) {
        is Dynamic -> text
        is Resource -> context.getString(resId, *args.toTypedArray())
    }
}

/** Для использования прямо в Composable-теле (например, текст ошибки в поле state). */
@Composable
fun UiText.asComposeString(): String = when (this) {
    is UiText.Dynamic -> text
    is UiText.Resource -> stringResource(resId, *args.toTypedArray())
}
