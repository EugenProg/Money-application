package com.kogen.money.domain

import com.kogen.money.domain.model.BudgetSettings
import com.kogen.money.domain.model.BudgetStatus
import com.kogen.money.domain.model.DayType
import com.kogen.money.domain.model.Expense
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * Вся арифметика бюджета в одном месте: сколько можно тратить в конкретный день/месяц,
 * сколько уже потрачено и какой статус (зелёный/жёлтый/красный) это даёт.
 *
 * Важно: месячный бюджет — это [BudgetSettings.monthlySalary] как есть, она не считается из
 * дневных лимитов и календаря. 1-го числа месяц просто начинает жить с этой суммой заново —
 * недотраты/перерасход прошлого месяца на неё не влияют.
 */
object BudgetCalculator {

    /** Выше этой доли лимита — статус WARNING, выше 1.0 — OVER. */
    private const val WARNING_THRESHOLD = 0.8

    fun dailyLimit(settings: BudgetSettings, date: LocalDate): Long =
        settings.amountFor(DayType.of(date))

    fun monthlyBudget(settings: BudgetSettings): Long = settings.monthlySalary

    /**
     * Сколько должно было бы уйти к [today], если бы траты весь месяц шли ровно по дневным
     * лимитам (будни/сб/вс) — "по графику". Считается от 1-го числа месяца [today] до [today]
     * включительно.
     */
    fun idealSpentToDate(settings: BudgetSettings, today: LocalDate): Long {
        val yearMonth = YearMonth.from(today)
        var total = 0L
        for (day in 1..today.dayOfMonth) {
            total += dailyLimit(settings, yearMonth.atDay(day))
        }
        return total
    }

    /** Сколько по плану должно остаться от месячного бюджета именно сегодня. */
    fun expectedRemainingToday(settings: BudgetSettings, today: LocalDate): Long =
        monthlyBudget(settings) - idealSpentToDate(settings, today)

    /**
     * Сумма дневных лимитов (будни/сб/вс) по всем дням месяца [yearMonth] — не бюджет, а просто
     * проверка на вменяемость настроек: если это больше зарплаты, дневные суммы для этого месяца
     * "не помещаются" в зарплату, даже если формально её никогда не превысить сверху (месячный
     * бюджет — [monthlyBudget], фиксированная сумма, и дневные лимиты с ним не суммируются).
     */
    fun sumOfDailyLimits(settings: BudgetSettings, yearMonth: YearMonth): Long {
        var total = 0L
        for (day in 1..yearMonth.lengthOfMonth()) {
            total += dailyLimit(settings, yearMonth.atDay(day))
        }
        return total
    }

    fun spentOn(expenses: List<Expense>, date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Long =
        expenses.filter { it.localDate(zoneId) == date }.sumOf { it.amount }

    fun spentInMonth(expenses: List<Expense>, yearMonth: YearMonth, zoneId: ZoneId = ZoneId.systemDefault()): Long =
        expenses.filter { YearMonth.from(it.localDate(zoneId)) == yearMonth }.sumOf { it.amount }

    fun statusFor(spent: Long, limit: Long): BudgetStatus {
        if (limit <= 0) return if (spent <= 0) BudgetStatus.GOOD else BudgetStatus.OVER
        val ratio = spent.toDouble() / limit.toDouble()
        return when {
            ratio > 1.0 -> BudgetStatus.OVER
            ratio > WARNING_THRESHOLD -> BudgetStatus.WARNING
            else -> BudgetStatus.GOOD
        }
    }

    /** Сводка по одному дню месяца — используется на экране статистики. */
    data class DaySummary(
        val date: LocalDate,
        val limit: Long,
        val spent: Long,
    ) {
        val remaining: Long get() = limit - spent
        val status: BudgetStatus get() = statusFor(spent, limit)
    }

    fun daySummaries(
        settings: BudgetSettings,
        expenses: List<Expense>,
        yearMonth: YearMonth,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<DaySummary> = (1..yearMonth.lengthOfMonth()).map { day ->
        val date = yearMonth.atDay(day)
        DaySummary(
            date = date,
            limit = dailyLimit(settings, date),
            spent = spentOn(expenses, date, zoneId),
        )
    }
}
