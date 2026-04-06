package com.expensetracker.data.mapper

import com.expensetracker.data.local.entity.UserProfileEntity
import com.expensetracker.domain.model.UserProfile

fun UserProfileEntity.toDomain() = UserProfile(
    userId = userId,
    name = name,
    email = email,
    avatarUrl = avatarUrl,
    currency = currency,
    currencySymbol = currencySymbol,
    isDarkMode = isDarkMode,
    isBiometricEnabled = isBiometricEnabled,
    isCloudSyncEnabled = isCloudSyncEnabled,
    monthlyBudget = monthlyBudget
)

fun UserProfile.toEntity() = UserProfileEntity(
    userId = userId,
    name = name,
    email = email,
    avatarUrl = avatarUrl,
    currency = currency,
    currencySymbol = currencySymbol,
    isDarkMode = isDarkMode,
    isBiometricEnabled = isBiometricEnabled,
    isCloudSyncEnabled = isCloudSyncEnabled,
    monthlyBudget = monthlyBudget,
)

fun UserProfile.toFirestoreMap() = mapOf(
    "userId" to userId,
    "name" to name,
    "email" to email,
    "avatarUrl" to avatarUrl,
    "currency" to currency,
    "currencySymbol" to currencySymbol,
    "isDarkMode" to isDarkMode,
    "isBiometricEnabled" to isBiometricEnabled,
    "isCloudSyncEnabled" to isCloudSyncEnabled,
    "monthlyBudget" to monthlyBudget,
    "updatedAt" to System.currentTimeMillis()
)

fun Map<String, Any?>.toUserProfileEntity(userId: String) = UserProfileEntity(
    userId = userId,
    name = this["name"] as? String ?: "",
    email = this["email"] as? String ?: "",
    avatarUrl = this["avatarUrl"] as? String,
    currency = this["currency"] as? String ?: "INR",
    currencySymbol = this["currencySymbol"] as? String ?: "₹",
    isDarkMode = this["isDarkMode"] as? Boolean ?: true,
    isBiometricEnabled = this["isBiometricEnabled"] as? Boolean ?: false,
    isCloudSyncEnabled = this["isCloudSyncEnabled"] as? Boolean ?: false,
    monthlyBudget = (this["monthlyBudget"] as? Number)?.toDouble() ?: 0.0,
)