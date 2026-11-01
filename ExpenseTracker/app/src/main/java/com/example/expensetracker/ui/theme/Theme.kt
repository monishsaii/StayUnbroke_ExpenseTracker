package com.example.expensetracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColors = darkColorScheme(
    primary = AccentTeal,
    onPrimary = BgDark,
    primaryContainer = SurfaceDarkTealTint,
    onPrimaryContainer = AccentTeal,
    secondary = AccentOrange,
    background = BgDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceDarkElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark,
    error = BudgetRed
)

// A darker, more-saturated teal for the light theme so text/icons on it stay readable on white.
private val AccentTealOnLight = Color(0xFF00A382)

private val LightColors = lightColorScheme(
    primary = AccentTealOnLight,
    onPrimary = Color.White,
    primaryContainer = SurfaceLightTealTint,
    onPrimaryContainer = AccentTealOnLight,
    secondary = AccentOrange,
    background = BgLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFF0F2F4),
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight,
    error = BudgetRed
)

/** Shared rounded-corner language — larger radii read as "premium fintech" rather than default M3 boxiness. */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ExpenseTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
