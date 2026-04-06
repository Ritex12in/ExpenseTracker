package com.expensetracker.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class SpendingChallenge(
    val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val limitAmount: Double,
    val spentAmount: Double,
    val category: Category?,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val streakDays: Int,
    val isActive: Boolean
) {
    val progress get() = if (limitAmount > 0) (spentAmount / limitAmount).coerceIn(0.0, 1.0) else 0.0
    val isBreached get() = spentAmount > limitAmount
    val daysLeft get() = ChronoUnit.DAYS.between(LocalDate.now(), endDate).toInt()
}