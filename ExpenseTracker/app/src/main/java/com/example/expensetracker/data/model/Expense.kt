package com.example.expensetracker.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/** Firestore document at users/{uid}/expenses/{expenseId}. */
data class Expense(
    @DocumentId
    val id: String = "",
    val amount: Double = 0.0,
    val category: String = "",
    val note: String = "",
    val date: Date = Date(),
    @get:PropertyName("isRecurring")
    val isRecurring: Boolean = false,
    val recurringRule: RecurringRule? = null,
    @ServerTimestamp
    val createdAt: Date? = null,
    @ServerTimestamp
    val updatedAt: Date? = null
) {
    /** Used for writes so server-timestamp fields aren't clobbered client-side. */
    fun toFirestoreMap(): Map<String, Any?> = mapOf(
        "amount" to amount,
        "category" to category,
        "note" to note,
        "date" to date,
        "isRecurring" to isRecurring,
        "recurringRule" to recurringRule?.toMap()
    )
}

data class RecurringRule(
    val frequency: String = "monthly", // "daily" | "weekly" | "monthly"
    val dayOfMonth: Int? = null,
    val dayOfWeek: Int? = null,
    val lastGeneratedDate: Date? = null
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "frequency" to frequency,
        "dayOfMonth" to dayOfMonth,
        "dayOfWeek" to dayOfWeek,
        "lastGeneratedDate" to lastGeneratedDate
    )
}
