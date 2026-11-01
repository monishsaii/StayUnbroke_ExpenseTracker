package com.example.expensetracker.ui.theme

import androidx.compose.ui.graphics.Color

// Core accents — teal for "healthy/positive", orange for warmth/highlight, matches
// the reference fintech app's Bitcoin-orange + earn-teal accent pairing.
val AccentTeal = Color(0xFF00D9A3)
val AccentTealDim = Color(0xFF0B3B31)
val AccentOrange = Color(0xFFF7931A)
val AccentBlue = Color(0xFF4C8DFF)
val AccentPurple = Color(0xFF9C6BFF)

// Dark surfaces — near-black base with slightly-lifted card layers, not pure #000
// so cards read as distinct elevation levels rather than flat black-on-black.
val BgDark = Color(0xFF0A0E12)
val SurfaceDark = Color(0xFF12181F)
val SurfaceDarkElevated = Color(0xFF1A222B)
val SurfaceDarkTealTint = Color(0xFF0F1F1A) // used for "earn/positive" cards, like the reference's green-glass card
val BorderDark = Color(0xFF232C36)

val TextPrimaryDark = Color(0xFFF4F6F8)
val TextSecondaryDark = Color(0xFF8B96A3)
val TextTertiaryDark = Color(0xFF5C6673)

// Light theme — kept clean, not just an inverted dark theme.
val BgLight = Color(0xFFF7F8FA)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceLightTealTint = Color(0xFFE6FBF5)
val BorderLight = Color(0xFFE7EAED)
val TextPrimaryLight = Color(0xFF14181D)
val TextSecondaryLight = Color(0xFF6B7480)

// Status colors — shared across both themes.
val BudgetGreen = AccentTeal
val BudgetAmber = Color(0xFFFFB020)
val BudgetRed = Color(0xFFFF5C5C)

// Fixed category palette (cycled by index), tuned to sit well on dark surfaces.
val CategoryPalette = listOf(
    Color(0xFFFF7A59), Color(0xFF4C8DFF), Color(0xFF9C6BFF), Color(0xFFFF5C93),
    Color(0xFFF7931A), Color(0xFF00D9A3), Color(0xFF6BCB77), Color(0xFF8B96A3)
)
