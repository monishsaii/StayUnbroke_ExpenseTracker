package com.example.expensetracker.data.model

import com.google.firebase.firestore.DocumentId

data class Category(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val icon: String = "category",
    val colorHex: String = "#4CAF50",
    val isDefault: Boolean = true
)

/** Seeded into users/{uid}/categories on first registration. */
val DEFAULT_CATEGORIES = listOf(
    Category(name = "Food", icon = "restaurant", colorHex = "#FF7043"),
    Category(name = "Travel", icon = "directions_bus", colorHex = "#42A5F5"),
    Category(name = "Education", icon = "school", colorHex = "#7E57C2"),
    Category(name = "Entertainment", icon = "movie", colorHex = "#EC407A"),
    Category(name = "Shopping", icon = "shopping_bag", colorHex = "#FFA726"),
    Category(name = "Bills", icon = "receipt_long", colorHex = "#26A69A"),
    Category(name = "Health", icon = "health_and_safety", colorHex = "#66BB6A"),
    Category(name = "Other", icon = "more_horiz", colorHex = "#78909C")
)
