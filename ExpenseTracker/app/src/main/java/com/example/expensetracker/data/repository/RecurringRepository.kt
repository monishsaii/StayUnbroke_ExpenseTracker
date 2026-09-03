package com.example.expensetracker.data.repository

import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.model.RecurringTemplate
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecurringRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val expenseRepository: ExpenseRepository
) {
    private fun templatesRef(uid: String) =
        firestore.collection("users").document(uid).collection("recurringExpenses")

    fun observeTemplates(uid: String): Flow<List<RecurringTemplate>> = callbackFlow {
        val registration = templatesRef(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toObjects(RecurringTemplate::class.java).orEmpty())
        }
        awaitClose { registration.remove() }
    }

    suspend fun addTemplate(uid: String, template: RecurringTemplate): Result<Unit> = runCatching {
        val doc = templatesRef(uid).document()
        doc.set(template.copy(id = doc.id)).await()
    }

    suspend fun updateTemplate(uid: String, template: RecurringTemplate): Result<Unit> = runCatching {
        templatesRef(uid).document(template.id).set(template).await()
    }

    suspend fun deleteTemplate(uid: String, templateId: String): Result<Unit> = runCatching {
        templatesRef(uid).document(templateId).delete().await()
    }

    suspend fun setActive(uid: String, templateId: String, isActive: Boolean): Result<Unit> = runCatching {
        templatesRef(uid).document(templateId)
            .set(mapOf("isActive" to isActive), com.google.firebase.firestore.SetOptions.merge())
            .await()
    }

    /**
     * Called by RecurringExpenseWorker (daily). For every active template whose
     * scheduled occurrence has passed since lastGeneratedDate, creates a real
     * Expense (via ExpenseRepository, so the month's budget.spent stays in sync)
     * and stamps lastGeneratedDate so it isn't generated twice.
     */
    suspend fun generateDueExpenses(uid: String) {
        val snapshot = templatesRef(uid).get().await()
        val templates = snapshot.toObjects(RecurringTemplate::class.java)
        val today = Date()

        templates.filter { it.isActive }.forEach { template ->
            if (isDue(template, today)) {
                val expense = Expense(
                    amount = template.amount,
                    category = template.category,
                    note = if (template.note.isBlank()) "Autopay" else template.note,
                    date = today,
                    isRecurring = true
                )
                val result = expenseRepository.addExpense(uid, expense)
                if (result.isSuccess) {
                    templatesRef(uid).document(template.id)
                        .set(mapOf("lastGeneratedDate" to today), com.google.firebase.firestore.SetOptions.merge())
                        .await()
                }
            }
        }
    }

    private fun isDue(template: RecurringTemplate, today: Date): Boolean {
        val last = template.lastGeneratedDate
        val cal = Calendar.getInstance()

        return when (template.frequency) {
            "daily" -> last == null || !isSameDay(last, today)
            "weekly" -> {
                val todayDow = cal.apply { time = today }.get(Calendar.DAY_OF_WEEK)
                val targetDow = template.dayOfWeek ?: todayDow
                todayDow == targetDow && (last == null || !isSameWeek(last, today))
            }
            "monthly" -> {
                val todayDom = cal.apply { time = today }.get(Calendar.DAY_OF_MONTH)
                val targetDom = template.dayOfMonth ?: 1
                todayDom >= targetDom && (last == null || !isSameMonth(last, today))
            }
            else -> false
        }
    }

    private fun isSameDay(a: Date, b: Date): Boolean {
        val ca = Calendar.getInstance().apply { time = a }
        val cb = Calendar.getInstance().apply { time = b }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) && ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
    }

    private fun isSameWeek(a: Date, b: Date): Boolean {
        val ca = Calendar.getInstance().apply { time = a }
        val cb = Calendar.getInstance().apply { time = b }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) && ca.get(Calendar.WEEK_OF_YEAR) == cb.get(Calendar.WEEK_OF_YEAR)
    }

    private fun isSameMonth(a: Date, b: Date): Boolean {
        val ca = Calendar.getInstance().apply { time = a }
        val cb = Calendar.getInstance().apply { time = b }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) && ca.get(Calendar.MONTH) == cb.get(Calendar.MONTH)
    }
}
