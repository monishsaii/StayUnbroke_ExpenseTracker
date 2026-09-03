package com.example.expensetracker.data.repository

import com.example.expensetracker.data.model.DEFAULT_CATEGORIES
import com.example.expensetracker.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    val currentUserId: String? get() = auth.currentUser?.uid
    val isLoggedIn: Boolean get() = auth.currentUser != null

    suspend fun register(email: String, password: String, displayName: String): Result<Unit> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: error("Registration failed: no UID returned")

        val profile = UserProfile(uid = uid, displayName = displayName, email = email)
        firestore.collection("users").document(uid).set(profile).await()

        seedDefaultCategories(uid)
    }

    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await()
        Unit
    }

    fun logout() = auth.signOut()

    suspend fun getProfile(uid: String): UserProfile? {
        val snapshot = firestore.collection("users").document(uid).get().await()
        return snapshot.toObject(UserProfile::class.java)
    }

    suspend fun updateProfile(uid: String, displayName: String, phoneNumber: String): Result<Unit> = runCatching {
        firestore.collection("users").document(uid)
            .set(mapOf("displayName" to displayName, "phoneNumber" to phoneNumber), com.google.firebase.firestore.SetOptions.merge())
            .await()
    }

    /** Populates users/{uid}/categories with the default set so the UI always has something to show. */
    private suspend fun seedDefaultCategories(uid: String) {
        val categoriesRef = firestore.collection("users").document(uid).collection("categories")
        val existing = categoriesRef.limit(1).get().await()
        if (!existing.isEmpty) return

        val batch = firestore.batch()
        DEFAULT_CATEGORIES.forEach { category ->
            val doc = categoriesRef.document()
            batch.set(doc, category.copy(id = doc.id))
        }
        batch.commit().await()
    }
}
