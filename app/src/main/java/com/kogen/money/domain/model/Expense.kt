package com.kogen.money.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Одна трата. Хранится в Firestore в коллекции users/{uid}/expenses.
 * [id] пустой у ещё не сохранённого объекта — Firestore сам генерирует id документа.
 */
data class Expense(
    val id: String = "",
    val amount: Long = 0,
    val timestampMillis: Long = 0,
    val note: String = "",
) {
    fun localDate(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(timestampMillis).atZone(zoneId).toLocalDate()
}
