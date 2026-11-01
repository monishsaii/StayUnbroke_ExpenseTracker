package com.example.expensetracker.data.repository

import com.example.expensetracker.data.model.Budget
import com.example.expensetracker.data.model.toBudget
import com.example.expensetracker.data.model.toBudgets
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun budgetsRef(uid: String) =
        firestore.collection("users").document(uid).collection("budgets")

    fun budgetDocRef(uid: String, monthKey: String): DocumentReference =
        budgetsRef(uid).document(monthKey)

    /** Live stream of a single month's budget; `spent` updates in real time as expenses change. */
    fun observeBudget(uid: String, monthKey: String): Flow<Budget?> = callbackFlow {
        val registration = budgetDocRef(uid, monthKey).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toBudget())
        }
        awaitClose { registration.remove() }
    }

    /** Sets/updates just the limit for a month, preserving any existing `spent` total. */
    suspend fun setBudgetLimit(
        uid: String,
        monthKey: String,
        limit: Double,
        categoryLimits: Map<String, Double> = emptyMap()
    ): Result<Unit> = runCatching {
        budgetDocRef(uid, monthKey).set(
            mapOf("limit" to limit, "categoryLimits" to categoryLimits),
            SetOptions.merge()
        ).await()
    }

    suspend fun getBudgetOnce(uid: String, monthKey: String): Budget? {
        val snapshot = budgetDocRef(uid, monthKey).get().await()
        if (!snapshot.exists()) return null
        return snapshot.toBudget()
    }

    suspend fun getBudgetHistory(uid: String, limit: Int = 12): List<Budget> {
        val snapshot = budgetsRef(uid).get().await()
        return snapshot.toBudgets()
            .sortedByDescending { it.month }
            .take(limit)
    }
}
