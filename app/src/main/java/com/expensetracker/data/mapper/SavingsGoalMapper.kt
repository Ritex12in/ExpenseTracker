package com.expensetracker.data.mapper

import com.expensetracker.core.utils.iconResFromName
import com.expensetracker.core.utils.iconResName
import com.expensetracker.core.utils.toColor
import com.expensetracker.core.utils.toHex
import com.expensetracker.data.local.entity.SavingsGoalEntity
import com.expensetracker.domain.model.SavingsGoal

fun SavingsGoalEntity.toDomain() = SavingsGoal(
    id = id,
    userId = userId,
    title = title,
    targetAmount = targetAmount,
    savedAmount = savedAmount,
    deadline = deadline,
    iconRes = iconResFromName(iconRes),
    color = colorHex.toColor()
)

fun SavingsGoal.toEntity() = SavingsGoalEntity(
    id = id,
    userId = userId,
    title = title,
    targetAmount = targetAmount,
    savedAmount = savedAmount,
    deadline = deadline,
    iconRes = iconResName(iconRes),
    colorHex = color.toHex(),
    updatedAt = System.currentTimeMillis()
)

fun SavingsGoal.toFirestoreMap() = mapOf(
    "id" to id,
    "userId" to userId,
    "title" to title,
    "targetAmount" to targetAmount,
    "savedAmount" to savedAmount,
    "deadline" to deadline?.toString(),
    "iconRes" to iconResName(iconRes),
    "colorHex" to color.toHex(),
    "updatedAt" to System.currentTimeMillis()
)

fun Map<String, Any?>.toSavingsGoalEntity(userId: String) = SavingsGoalEntity(
    id = this["id"] as? String ?: "",
    userId = userId,
    title = this["title"] as? String ?: "",
    targetAmount = (this["targetAmount"] as? Number)?.toDouble() ?: 0.0,
    savedAmount = (this["savedAmount"] as? Number)?.toDouble() ?: 0.0,
    deadline = (this["deadline"] as? String)?.let { java.time.LocalDate.parse(it) },
    iconRes = this["iconRes"] as? String ?: "ic_goal_default",
    colorHex = this["colorHex"] as? String ?: "#00C896",
)