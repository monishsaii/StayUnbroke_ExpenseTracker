package com.example.expensetracker.data.repository

import com.example.expensetracker.data.model.Expense
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val budgetRepository: BudgetRepository
) {
    private fun expensesRef(uid: String) =
        firestore.collection("users").document(uid).collection("expenses")

    /** Live stream of all expenses for a user, newest first. Used by the History screen. */
    fun observeExpenses(uid: String): Flow<List<Expense>> = callbackFlow {
        val registration = expensesRef(uid)
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(Expense::class.java).orEmpty())
            }
        awaitClose { registration.remove() }
    }

    /** Live stream scoped to a single calendar month. Used by the Dashboard. */
    fun observeExpensesForMonth(uid: String, monthKey: String): Flow<List<Expense>> = callbackFlow {
        val (start, end) = monthBounds(monthKey)
        val registration = expensesRef(uid)
            .whereGreaterThanOrEqualTo("date", start)
            .whereLessThan("date", end)
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(Expense::class.java).orEmpty())
            }
        awaitClose { registration.remove() }
    }

    /**
     * Adds an expense and atomically bumps that month's Budget.spent in the
     * same transaction, so the two values never drift out of sync.
     */
    suspend fun addExpense(uid: String, expense: Expense): Result<Unit> = runCatching {
        val monthKey = monthKeyOf(expense.date)
        val expenseDoc = expensesRef(uid).document()
        val budgetDoc = budgetRepository.budgetDocRef(uid, monthKey)

        firestore.runTransaction { txn ->
            val budgetSnapshot = txn.get(budgetDoc)
            val currentSpent = budgetSnapshot.getDouble("spent") ?: 0.0
            val currentLimit = budgetSnapshot.getDouble("limit") ?: 0.0

            txn.set(expenseDoc, expense.toFirestoreMap())
            txn.set(
                budgetDoc,
                mapOf("spent" to currentSpent + expense.amount, "limit" to currentLimit),
                SetOptions.merge()
            )
        }.await()
    }

    suspend fun updateExpense(uid: String, oldExpense: Expense, newExpense: Expense): Result<Unit> = runCatching {
        val oldMonthKey = monthKeyOf(oldExpense.date)
        val newMonthKey = monthKeyOf(newExpense.date)
        val expenseDoc = expensesRef(uid).document(oldExpense.id)

        firestore.runTransaction { txn ->
            if (oldMonthKey == newMonthKey) {
                val budgetDoc = budgetRepository.budgetDocRef(uid, oldMonthKey)
                val snap = txn.get(budgetDoc)
                val currentSpent = snap.getDouble("spent") ?: 0.0
                val delta = newExpense.amount - oldExpense.amount

                txn.set(expenseDoc, newExpense.toFirestoreMap(), SetOptions.merge())
                txn.set(budgetDoc, mapOf("spent" to currentSpent + delta), SetOptions.merge())
            } else {
                // Amount moves between two months' buckets: subtract from old, add to new.
                val oldBudgetDoc = budgetRepository.budgetDocRef(uid, oldMonthKey)
                val newBudgetDoc = budgetRepository.budgetDocRef(uid, newMonthKey)
                val oldSnap = txn.get(oldBudgetDoc)
                val newSnap = txn.get(newBudgetDoc)
                val oldSpent = oldSnap.getDouble("spent") ?: 0.0
                val newSpent = newSnap.getDouble("spent") ?: 0.0

                txn.set(expenseDoc, newExpense.toFirestoreMap(), SetOptions.merge())
                txn.set(oldBudgetDoc, mapOf("spent" to (oldSpent - oldExpense.amount).coerceAtLeast(0.0)), SetOptions.merge())
                txn.set(newBudgetDoc, mapOf("spent" to newSpent + newExpense.amount), SetOptions.merge())
            }
        }.await()
    }

    suspend fun deleteExpense(uid: String, expense: Expense): Result<Unit> = runCatching {
        val monthKey = monthKeyOf(expense.date)
        val expenseDoc = expensesRef(uid).document(expense.id)
        val budgetDoc = budgetRepository.budgetDocRef(uid, monthKey)

        firestore.runTransaction { txn ->
            val snap = txn.get(budgetDoc)
            val currentSpent = snap.getDouble("spent") ?: 0.0
            txn.delete(expenseDoc)
            txn.set(budgetDoc, mapOf("spent" to (currentSpent - expense.amount).coerceAtLeast(0.0)), SetOptions.merge())
        }.await()
    }

    /** One-shot fetch of a specific month's expenses — used by the Monthly Report (current vs. previous month). */
    suspend fun getExpensesForMonthOnce(uid: String, monthKey: String): List<Expense> {
        val (start, end) = monthBounds(monthKey)
        val snapshot = expensesRef(uid)
            .whereGreaterThanOrEqualTo("date", start)
            .whereLessThan("date", end)
            .get()
            .await()
        return snapshot.toObjects(Expense::class.java)
    }

    /** One-shot fetch of everything, used by CSV/PDF export — no live listener needed. */
    suspend fun getAllExpensesOnce(uid: String): List<Expense> {
        val snapshot = expensesRef(uid).orderBy("date", Query.Direction.DESCENDING).get().await()
        return snapshot.toObjects(Expense::class.java)
    }

    /** One-shot fetch used when AddEditExpenseScreen opens with an existing expenseId. */
    suspend fun getExpenseById(uid: String, expenseId: String): Expense? {
        val snapshot = expensesRef(uid).document(expenseId).get().await()
        return snapshot.toObject(Expense::class.java)
    }

    fun monthKeyOf(date: Date): String = SimpleDateFormat("yyyy-MM", Locale.US).format(date)

    private fun monthBounds(monthKey: String): Pair<Date, Date> {
        val format = SimpleDateFormat("yyyy-MM", Locale.US)
        val parsed = format.parse(monthKey) ?: Date()
        val cal = Calendar.getInstance().apply {
            time = parsed
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val startDate = cal.time
        cal.add(Calendar.MONTH, 1)
        return startDate to cal.time
    }
}
