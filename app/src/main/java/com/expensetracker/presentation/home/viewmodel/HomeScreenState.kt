package com.expensetracker.presentation.home.viewmodel

import com.expensetracker.domain.model.CategorySpending
import com.expensetracker.domain.model.SavingsGoal
import com.expensetracker.domain.model.SpendingChallenge
import com.expensetracker.domain.model.Transaction
import com.expensetracker.domain.model.WeeklyData

data class HomeScreenState(
    val isLoading: Boolean = true,
    val totalBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val savingsRate: Float = 0f,
    val recentTransactions: List<Transaction> = emptyList(),
    val weeklyData: List<WeeklyData> = emptyList(),
    val topCategories: List<CategorySpending> = emptyList(),
    val activeGoal: SavingsGoal? = null,
    val activeChallenge: SpendingChallenge? = null,
    val pendingNotifications: Int = 0,
    val userName: String = "",
    val currency: String = "₹",
    val error: String? = null
)