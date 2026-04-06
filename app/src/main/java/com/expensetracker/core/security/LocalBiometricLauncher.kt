package com.expensetracker.core.security

import androidx.compose.runtime.staticCompositionLocalOf

val LocalBiometricLauncher = staticCompositionLocalOf<BiometricLauncher?> {
    null
}