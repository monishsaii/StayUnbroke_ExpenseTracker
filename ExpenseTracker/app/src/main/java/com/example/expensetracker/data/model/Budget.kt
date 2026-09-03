package com.example.expensetracker.data.model

/** Document ID / month string. Lives at users/{uid}/budgets/{month}. */
data class Budget(
    val month: String = "",
    val limit: Double = 0.0,
    val spent: Double = 0.0,
    val categoryLimits: Map<String, Double> = emptyMap()
) {
    val percentUsed: Double
        get() = if (limit <= 0.0) 0.0 else (spent / limit) * 100.0

    val alertLevel: BudgetAlertLevel
        get() = when {
            percentUsed >= 100.0 -> BudgetAlertLevel.EXCEEDED
            percentUsed >= 80.0 -> BudgetAlertLevel.APPROACHING
            else -> BudgetAlertLevel.OK
        }
}

enum class BudgetAlertLevel { OK, APPROACHING, EXCEEDED }
