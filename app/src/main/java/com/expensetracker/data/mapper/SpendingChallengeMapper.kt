package com.expensetracker.data.mapper

import com.expensetracker.data.local.entity.SpendingChallengeEntity
import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.SpendingChallenge

fun SpendingChallengeEntity.toDomain() = SpendingChallenge(
    id = id,
    userId = userId,
    title = title,
    description = description,
    limitAmount = limitAmount,
    spentAmount = spentAmount,
    category = category?.let { Category.fromName(it) },
    startDate = startDate,
    endDate = endDate,
    streakDays = streakDays,
    isActive = isActive
)

fun SpendingChallenge.toEntity() = SpendingChallengeEntity(
    id = id,
    userId = userId,
    title = title,
    description = description,
    limitAmount = limitAmount,
    spentAmount = spentAmount,
    category = category?.name,
    startDate = startDate,
    endDate = endDate,
    streakDays = streakDays,
    isActive = isActive,
    updatedAt = System.currentTimeMillis()
)

fun SpendingChallenge.toFirestoreMap() = mapOf(
    "id" to id,
    "userId" to userId,
    "title" to title,
    "description" to description,
    "limitAmount" to limitAmount,
    "spentAmount" to spentAmount,
    "category" to category?.name,
    "startDate" to startDate.toString(),
    "endDate" to endDate.toString(),
    "streakDays" to streakDays,
    "isActive" to isActive,
    "updatedAt" to System.currentTimeMillis()
)

fun Map<String, Any?>.toSpendingChallengeEntity(userId: String) = SpendingChallengeEntity(
    id = this["id"] as? String ?: "",
    userId = userId,
    title = this["title"] as? String ?: "",
    description = this["description"] as? String ?: "",
    limitAmount = (this["limitAmount"] as? Number)?.toDouble() ?: 0.0,
    spentAmount = (this["spentAmount"] as? Number)?.toDouble() ?: 0.0,
    category = this["category"] as? String,
    startDate = java.time.LocalDate.parse(
        this["startDate"] as? String ?: java.time.LocalDate.now().toString()
    ),
    endDate = java.time.LocalDate.parse(
        this["endDate"] as? String ?: java.time.LocalDate.now().plusDays(30).toString()
    ),
    streakDays = (this["streakDays"] as? Number)?.toInt() ?: 0,
    isActive = this["isActive"] as? Boolean ?: true,
)