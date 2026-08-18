package com.kogen.money.ui.common

/** "12345" -> "12 345". Валюту намеренно не подписываем — добавь свой символ здесь, если нужно. */
fun Long.formatAmount(): String {
    val negative = this < 0
    val digits = kotlin.math.abs(this).toString()
    val grouped = digits.reversed()
        .chunked(3)
        .joinToString(" ")
        .reversed()
    return if (negative) "-$grouped" else grouped
}
