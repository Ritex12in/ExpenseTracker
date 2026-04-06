package com.expensetracker.presentation.insight.viewmodel

import com.expensetracker.domain.model.CategorySpending
import com.expensetracker.domain.model.MonthlyData
import com.expensetracker.domain.model.Transaction
import com.expensetracker.domain.model.WeeklyData

data class InsightsScreenState(
    val isLoading: Boolean = true,
    val selectedPeriod: InsightsPeriod = InsightsPeriod.THIS_MONTH,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netSavings: Double = 0.0,
    val categoryBreakdown: List<CategorySpending> = emptyList(),
    val weeklyTrend: List<WeeklyData> = emptyList(),
    val monthlyTrend: List<MonthlyData> = emptyList(),
    val topMerchant: String = "",
    val avgDailySpend: Double = 0.0,
    val biggestExpense: Transaction? = null,
    val comparedToLastPeriod: Double = 0.0,   // % change
    val currency: String = "₹",
    val error: String? = null
)