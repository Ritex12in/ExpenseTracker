package com.expensetracker.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Green palette
val Green50 = Color(0xFFE8F5E9)
val Green100 = Color(0xFFC8E6C9)
val Green200 = Color(0xFFA5D6A7)
val Green400 = Color(0xFF66BB6A)
val Green500 = Color(0xFF4CAF50)
val Green600 = Color(0xFF43A047)
val Green700 = Color(0xFF388E3C)
val Green800 = Color(0xFF2E7D32)
val Green900 = Color(0xFF1B5E20)

val Teal400 = Color(0xFF26A69A)
val Teal600 = Color(0xFF00897B)

val RedAccent = Color(0xFFEF5350)
val OrangeAccent = Color(0xFFFF7043)

val SurfaceLight = Color(0xFFF9FBF9)
val SurfaceDark = Color(0xFF121812)
val CardLight = Color(0xFFFFFFFF)
val CardDark = Color(0xFF1E251E)

private val LightColorScheme = lightColorScheme(
    primary = Green600,
    onPrimary = Color.White,
    primaryContainer = Green100,
    onPrimaryContainer = Green900,
    secondary = Teal600,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB2DFDB),
    onSecondaryContainer = Color(0xFF004D40),
    background = SurfaceLight,
    onBackground = Color(0xFF1A1A1A),
    surface = CardLight,
    onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Green50,
    onSurfaceVariant = Color(0xFF444444),
    error = RedAccent,
    onError = Color.White,
    outline = Color(0xFFBDBDBD)
)

private val DarkColorScheme = darkColorScheme(
    primary = Green400,
    onPrimary = Color(0xFF003300),
    primaryContainer = Green800,
    onPrimaryContainer = Green100,
    secondary = Teal400,
    onSecondary = Color(0xFF002020),
    background = SurfaceDark,
    onBackground = Color(0xFFE8F5E9),
    surface = CardDark,
    onSurface = Color(0xFFE8F5E9),
    surfaceVariant = Color(0xFF243024),
    onSurfaceVariant = Color(0xFFA5D6A7),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF3A0000)
)

@Composable
fun ExpenseTrackerTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
