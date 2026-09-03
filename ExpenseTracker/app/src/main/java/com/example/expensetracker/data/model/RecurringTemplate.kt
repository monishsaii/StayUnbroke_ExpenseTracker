package com.example.expensetracker.data.model

import com.google.firebase.firestore.DocumentId
import java.util.Date

/**
 * An "autopay" rule: something charged automatically on a schedule
 * (subscriptions, rent, EMIs, etc.). Lives at users/{uid}/recurringExpenses/{id}.
 * RecurringExpenseWorker turns these into real Expense documents when due.
 */
data class RecurringTemplate(
    @DocumentId
    val id: String = "",
    val amount: Double = 0.0,
    val category: String = "",
    val note: String = "",
    val frequency: String = "monthly", // "daily" | "weekly" | "monthly"
    val dayOfMonth: Int? = null,        // used when frequency == "monthly", 1-28
    val dayOfWeek: Int? = null,         // used when frequency == "weekly", Calendar.SUNDAY..SATURDAY
    val isActive: Boolean = true,
    val lastGeneratedDate: Date? = null,
    val createdAt: Date = Date()
)
