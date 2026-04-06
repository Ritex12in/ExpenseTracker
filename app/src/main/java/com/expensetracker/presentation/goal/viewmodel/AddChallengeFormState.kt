package com.expensetracker.presentation.goal.viewmodel

import com.expensetracker.domain.model.Category

data class AddChallengeFormState(
    val title: String = "",
    val description: String = "",
    val limitAmount: String = "",
    val amountSpent: String = "",
    val category: Category? = null,
    val durationDays: Int = 30,
    val isSaving: Boolean = false,
    val error: String? = null
)