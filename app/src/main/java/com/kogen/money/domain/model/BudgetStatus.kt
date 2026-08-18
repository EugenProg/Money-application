package com.kogen.money.domain.model

/** Статус трат относительно лимита: зелёный / жёлтый (на грани) / красный (перерасход). */
enum class BudgetStatus {
    GOOD,
    WARNING,
    OVER,
}
