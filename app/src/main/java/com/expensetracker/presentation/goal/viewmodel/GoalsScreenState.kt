package com.expensetracker.presentation.goal.viewmodel

import com.expensetracker.domain.model.SavingsGoal
import com.expensetracker.domain.model.SpendingChallenge

data class GoalsScreenState(
    val isLoading: Boolean = true,
    val goals: List<SavingsGoal> = emptyList(),
    val challenges: List<SpendingChallenge> = emptyList(),
    val currency: String = "₹",
    val showAddGoalSheet: Boolean = false,
    val showAddChallengeSheet: Boolean = false,
    val editingGoal: SavingsGoal? = null,
    val editingChallenge: SpendingChallenge? = null,
    val error: String? = null
)