package com.kogen.money.domain.model

/**
 * Настройки бюджета. Хранится в Firestore как один документ на пользователя.
 *
 * [monthlySalary] — фиксированная сумма на месяц (зарплата): 1-го числа месячный бюджет просто
 * СТАНОВИТСЯ этой суммой, а не считается из дневных лимитов и календаря — недотраты/перерасход
 * прошлого месяца на неё не влияют.
 *
 * Дневные суммы (будни/сб/вс) — отдельная, независимая вещь: ориентир "сколько можно потратить
 * сегодня", не связанный арифметически с [monthlySalary].
 */
data class BudgetSettings(
    val monthlySalary: Long = 0,
    val weekdayAmount: Long = 0,
    val saturdayAmount: Long = 0,
    val sundayAmount: Long = 0,
) {
    fun amountFor(dayType: DayType): Long = when (dayType) {
        DayType.WEEKDAY -> weekdayAmount
        DayType.SATURDAY -> saturdayAmount
        DayType.SUNDAY -> sundayAmount
    }
}
