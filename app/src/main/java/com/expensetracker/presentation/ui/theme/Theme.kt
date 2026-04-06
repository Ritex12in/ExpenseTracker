package com.expensetracker.presentation.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Dark Color Scheme
private val DarkColorScheme = darkColorScheme(
    primary = TealGreen,
    onPrimary = NavyBlack,
    primaryContainer = NavyLight,
    onPrimaryContainer = TealGreenLight,

    secondary = VioletAccent,
    onSecondary = NavyBlack,
    secondaryContainer = NavyLight,
    onSecondaryContainer = VioletLight,

    tertiary = AmberYellow,
    onTertiary = NavyBlack,
    tertiaryContainer = NavyLight,
    onTertiaryContainer = AmberYellowLight,

    error = CoralRed,
    onError = NavyBlack,
    errorContainer = NavyLight,
    onErrorContainer = CoralRedLight,

    background = NavyDark,
    onBackground = TextPrimaryDark,

    surface = NavyMedium,
    onSurface = TextPrimaryDark,
    surfaceVariant = NavyLight,
    onSurfaceVariant = TextSecondaryDark,

    outline = NavyBorder,
    outlineVariant = TextTertiaryDark,

    inverseSurface = IcyWhite,
    inverseOnSurface = TextPrimaryLight,
    inversePrimary = TealGreenDim,

    surfaceTint = TealGreen,
    scrim = NavyBlack
)

// Light Color Scheme
private val LightColorScheme = lightColorScheme(
    primary = TealGreenDim,
    onPrimary = CloudWhite,
    primaryContainer = TealGreenLight,
    onPrimaryContainer = TealGreenDim,

    secondary = VioletAccent,
    onSecondary = CloudWhite,
    secondaryContainer = VioletLight,
    onSecondaryContainer = VioletAccent,

    tertiary = AmberYellowDim,
    onTertiary = CloudWhite,
    tertiaryContainer = AmberYellowLight,
    onTertiaryContainer = AmberYellowDim,

    error = CoralRedDim,
    onError = CloudWhite,
    errorContainer = CoralRedLight,
    onErrorContainer = CoralRedDim,

    background = IcyWhite,
    onBackground = TextPrimaryLight,

    surface = CloudWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = MistGray,
    onSurfaceVariant = TextSecondaryLight,

    outline = SteelGray,
    outlineVariant = TextTertiaryLight,

    inverseSurface = NavyDark,
    inverseOnSurface = TextPrimaryDark,
    inversePrimary = TealGreen,

    surfaceTint = TealGreenDim,
    scrim = NavyBlack
)

@Composable
fun ExpenseTrackerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}


object AppColor {
    val income = TealGreen
    val expense = CoralRed
    val warning = AmberYellow
    val info = VioletAccent

    val categoryColors = mapOf(
        "Food" to CatFood,
        "Transport" to CatTransport,
        "Shopping" to CatShopping,
        "Entertainment" to CatEntertainment,
        "Health" to CatHealth,
        "Bills" to CatBills,
        "Education" to CatEducation,
        "Other" to CatOther
    )
}