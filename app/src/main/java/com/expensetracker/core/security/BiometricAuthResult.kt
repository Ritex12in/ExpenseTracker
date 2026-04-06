package com.expensetracker.core.security

sealed interface BiometricAuthResult {
    data object Success : BiometricAuthResult
    data class Error(val code: Int, val message: String) : BiometricAuthResult
    data object Failed : BiometricAuthResult
    data object NotAvailable : BiometricAuthResult
}