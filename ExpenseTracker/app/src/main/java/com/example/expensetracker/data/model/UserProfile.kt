package com.example.expensetracker.data.model

/** Document at users/{uid} — profile fields, separate from sub-collections. */
data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val currency: String = "INR"
)
