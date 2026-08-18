package com.kogen.money.domain.model

import java.time.DayOfWeek
import java.time.LocalDate

/** Тип дня недели с точки зрения бюджета: будний, суббота, воскресенье. */
enum class DayType {
    WEEKDAY,
    SATURDAY,
    SUNDAY;

    companion object {
        fun of(date: LocalDate): DayType = when (date.dayOfWeek) {
            DayOfWeek.SATURDAY -> SATURDAY
            DayOfWeek.SUNDAY -> SUNDAY
            else -> WEEKDAY
        }
    }
}
