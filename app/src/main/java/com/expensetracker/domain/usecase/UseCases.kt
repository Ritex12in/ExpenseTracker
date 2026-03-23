package com.expensetracker.domain.usecase

import com.expensetracker.domain.model.*
import com.expensetracker.domain.repository.SmsNotificationRepository
import com.expensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

class GetDashboardSummaryUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(): Flow<DashboardSummary> {
        return combine(
            transactionRepository.getTotalIncome(),
            transactionRepository.getTotalExpense(),
            transactionRepository.getRecentTransactions(10)
        ) { income, expense, recent ->
            DashboardSummary(
                totalBalance = income - expense,
                totalIncome = income,
                totalExpense = expense,
                recentTransactions = recent
            )
        }
    }
}

class GetAnalyticsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(): Flow<AnalyticData> {
        return transactionRepository.getAllTransactions().map { transactions ->
            val monthlyData = buildMonthlyData(transactions)
            val categoryData = buildCategoryData(transactions)
            val weeklyData = buildWeeklyData(transactions)
            AnalyticData(monthlyData, categoryData, weeklyData)
        }
    }

    private fun buildMonthlyData(transactions: List<Transaction>): List<MonthlyData> {
        val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
        val grouped = transactions.groupBy { monthFormat.format(it.date) }
        val last6Months = getLast6Months()
        return last6Months.map { month ->
            val txns = grouped[month] ?: emptyList()
            MonthlyData(
                month = month,
                income = txns.filter { it.type == TransactionType.CREDIT }.sumOf { it.amount },
                expense = txns.filter { it.type == TransactionType.DEBIT }.sumOf { it.amount }
            )
        }
    }

    private fun getLast6Months(): List<String> {
        val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
        val calendar = Calendar.getInstance()
        return (5 downTo 0).map {
            calendar.time.let { date ->
                calendar.add(Calendar.MONTH, -1)
                monthFormat.format(date)
            }
        }.reversed()
    }

    private fun buildCategoryData(transactions: List<Transaction>): List<CategoryData> {
        val debitTransactions = transactions.filter { it.type == TransactionType.DEBIT }
        val totalExpense = debitTransactions.sumOf { it.amount }
        return debitTransactions
            .groupBy { it.category }
            .map { (category, txns) ->
                val amount = txns.sumOf { it.amount }
                CategoryData(
                    category = category,
                    amount = amount,
                    percentage = if (totalExpense > 0) (amount / totalExpense * 100).toFloat() else 0f
                )
            }
            .sortedByDescending { it.amount }
            .take(5)
    }

    private fun buildWeeklyData(transactions: List<Transaction>): List<WeeklyData> {
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val calendar = Calendar.getInstance()
        val last7Days = (6 downTo 0).map {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -it)
            cal.time
        }
        return last7Days.map { day ->
            val dayStr = dayFormat.format(day)
            val cal = Calendar.getInstance()
            cal.time = day
            val dayTxns = transactions.filter { txn ->
                val txnCal = Calendar.getInstance()
                txnCal.time = txn.date
                txnCal.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR) &&
                        txnCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
                        txn.type == TransactionType.DEBIT
            }
            WeeklyData(day = dayStr, amount = dayTxns.sumOf { it.amount })
        }
    }
}

class AddTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction): Long {
        return transactionRepository.insertTransaction(transaction)
    }
}

class ProcessSmsNotificationUseCase @Inject constructor(
    private val smsNotificationRepository: SmsNotificationRepository,
    private val transactionRepository: TransactionRepository
) {
    suspend fun confirmTransaction(notificationId: Long) {
        val notification = smsNotificationRepository.getSmsNotificationById(notificationId) ?: return
        val transaction = Transaction(
            amount = notification.parsedAmount,
            type = notification.parsedType,
            description = notification.parsedDescription,
            category = inferCategory(notification.parsedDescription),
            date = notification.receivedAt,
            bankName = notification.parsedBankName,
            isFromSms = true
        )
        val txnId = transactionRepository.insertTransaction(transaction)
        smsNotificationRepository.updateNotificationStatus(
            notificationId, NotificationStatus.ADDED, txnId
        )
    }

    suspend fun dismissTransaction(notificationId: Long) {
        smsNotificationRepository.updateNotificationStatus(notificationId, NotificationStatus.DISMISSED)
    }

    private fun inferCategory(description: String): String {
        val lower = description.lowercase()
        return when {
            lower.contains("food") || lower.contains("restaurant") ||
                    lower.contains("zomato") || lower.contains("swiggy") -> "Food"
            lower.contains("grocery") || lower.contains("mart") ||
                    lower.contains("supermarket") -> "Groceries"
            lower.contains("uber") || lower.contains("ola") ||
                    lower.contains("transport") || lower.contains("cab") -> "Transport"
            lower.contains("amazon") || lower.contains("flipkart") ||
                    lower.contains("shopping") -> "Shopping"
            lower.contains("bill") || lower.contains("electricity") ||
                    lower.contains("water") || lower.contains("internet") -> "Bills"
            lower.contains("hospital") || lower.contains("pharmacy") ||
                    lower.contains("doctor") -> "Healthcare"
            lower.contains("salary") || lower.contains("credit") -> "Income"
            else -> "Others"
        }
    }
}

class GetPendingNotificationsUseCase @Inject constructor(
    private val smsNotificationRepository: SmsNotificationRepository
) {
    fun getPendingCount(): Flow<Int> = smsNotificationRepository.getPendingNotificationCount()
    fun getAllNotifications(): Flow<List<SmsNotification>> = smsNotificationRepository.getAllSmsNotifications()
}
