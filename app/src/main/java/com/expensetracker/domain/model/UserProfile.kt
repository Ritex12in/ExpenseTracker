package com.expensetracker.domain.model

data class UserProfile(
    val userId: String,
    val name: String,
    val email: String,
    val avatarUrl: String?,
    val currency: String,
    val currencySymbol: String,
    val isDarkMode: Boolean,
    val isBiometricEnabled: Boolean,
    val isCloudSyncEnabled: Boolean,
    val monthlyBudget: Double
)