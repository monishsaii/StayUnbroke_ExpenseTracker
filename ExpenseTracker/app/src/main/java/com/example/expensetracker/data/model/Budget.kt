package com.example.expensetracker.data.model

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot

/** Document ID is the "yyyy-MM" month string. Lives at users/{uid}/budgets/{month}. */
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

fun DocumentSnapshot.toBudget(): Budget? {
    val budget = toObject(Budget::class.java) ?: return null
    return if (budget.month.isBlank()) budget.copy(month = id) else budget
}

fun QuerySnapshot.toBudgets(): List<Budget> {
    return documents.mapNotNull { it.toBudget() }
}

enum class BudgetAlertLevel { OK, APPROACHING, EXCEEDED }
