package com.expensetracker.domain.model

import java.util.Date

data class Transaction(
    val id: Long = 0,
    val amount: Double,
    val type: TransactionType,
    val description: String,
    val category: String,
    val date: Date,
    val bankName: String = "",
    val smsId: String = "",
    val isFromSms: Boolean = false
)

enum class TransactionType {
    CREDIT, DEBIT
}

data class SmsNotification(
    val id: Long = 0,
    val smsBody: String,
    val parsedAmount: Double,
    val parsedType: TransactionType,
    val parsedDescription: String,
    val parsedBankName: String,
    val receivedAt: Date,
    val status: NotificationStatus = NotificationStatus.PENDING,
    val transactionId: Long? = null
)

enum class NotificationStatus {
    PENDING,    // User hasn't acted yet
    ADDED,      // User confirmed and added to transactions
    DISMISSED   // User dismissed as false transaction
}

data class DashboardSummary(
    val totalBalance: Double,
    val totalIncome: Double,
    val totalExpense: Double,
    val recentTransactions: List<Transaction>
)

data class AnalyticData(
    val monthlyExpense: List<MonthlyData>,
    val categoryBreakdown: List<CategoryData>,
    val weeklySpending: List<WeeklyData>
)

data class MonthlyData(
    val month: String,
    val income: Double,
    val expense: Double
)

data class CategoryData(
    val category: String,
    val amount: Double,
    val percentage: Float
)

data class WeeklyData(
    val day: String,
    val amount: Double
)
