package com.example.expensetracker.data.repository

import com.example.expensetracker.data.model.Category
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private fun categoriesRef(uid: String) =
        firestore.collection("users").document(uid).collection("categories")

    fun observeCategories(uid: String): Flow<List<Category>> = callbackFlow {
        val registration = categoriesRef(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toObjects(Category::class.java).orEmpty())
        }
        awaitClose { registration.remove() }
    }

    suspend fun addCategory(uid: String, category: Category): Result<Unit> = runCatching {
        val doc = categoriesRef(uid).document()
        doc.set(category.copy(id = doc.id)).await()
    }

    suspend fun deleteCategory(uid: String, categoryId: String): Result<Unit> = runCatching {
        categoriesRef(uid).document(categoryId).delete().await()
    }
}
