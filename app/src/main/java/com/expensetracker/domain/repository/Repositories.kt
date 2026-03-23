package com.expensetracker.domain.repository

import com.expensetracker.domain.model.SmsNotification
import com.expensetracker.domain.model.NotificationStatus
import com.expensetracker.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    fun getRecentTransactions(limit: Int): Flow<List<Transaction>>
    suspend fun insertTransaction(transaction: Transaction): Long
    suspend fun deleteTransaction(id: Long)
    suspend fun getTransactionById(id: Long): Transaction?
    fun getTotalIncome(): Flow<Double>
    fun getTotalExpense(): Flow<Double>
    fun getTransactionsByCategory(): Flow<Map<String, Double>>
    fun getMonthlyTransactions(): Flow<List<Transaction>>
}

interface SmsNotificationRepository {
    fun getAllSmsNotifications(): Flow<List<SmsNotification>>
    fun getPendingNotifications(): Flow<List<SmsNotification>>
    fun getPendingNotificationCount(): Flow<Int>
    suspend fun insertSmsNotification(notification: SmsNotification): Long
    suspend fun updateNotificationStatus(id: Long, status: NotificationStatus, transactionId: Long? = null)
    suspend fun getSmsNotificationById(id: Long): SmsNotification?
    suspend fun isSmsAlreadyProcessed(smsBody: String): Boolean
}
