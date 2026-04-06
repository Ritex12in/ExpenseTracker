package com.expensetracker.domain.model

import androidx.compose.ui.graphics.Color
import java.time.LocalDate

data class SavingsGoal(
    val id: String,
    val userId: String,
    val title: String,
    val targetAmount: Double,
    val savedAmount: Double,
    val deadline: LocalDate?,
    val iconRes: Int,
    val color: Color
) {
    val progress get() = if (targetAmount > 0) (savedAmount / targetAmount).coerceIn(0.0, 1.0) else 0.0
    val remaining get() = (targetAmount - savedAmount).coerceAtLeast(0.0)
    val isCompleted get() = savedAmount >= targetAmount
}