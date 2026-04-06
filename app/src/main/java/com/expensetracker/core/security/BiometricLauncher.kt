package com.expensetracker.core.security

interface BiometricLauncher {
    fun launchBiometric(onResult: (BiometricAuthResult) -> Unit)
}