package com.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val name: String,
    val email: String,
    val avatarUrl: String?,
    val currency: String,
    val currencySymbol: String,
    val isDarkMode: Boolean,
    val isBiometricEnabled: Boolean,
    val isCloudSyncEnabled: Boolean,
    val monthlyBudget: Double,
    val updatedAt: Long = System.currentTimeMillis()
)