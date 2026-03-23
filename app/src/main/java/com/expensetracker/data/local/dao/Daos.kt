package com.expensetracker.data.local.dao

import androidx.room.*
import com.expensetracker.data.local.entity.SmsNotificationEntity
import com.expensetracker.data.local.entity.TransactionEntity
import com.expensetracker.domain.model.NotificationStatus
import com.expensetracker.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY date DESC LIMIT :limit")
    fun getRecentTransactions(limit: Int): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: Long)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): TransactionEntity?

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE type = 'CREDIT'")
    fun getTotalIncome(): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE type = 'DEBIT'")
    fun getTotalExpense(): Flow<Double>

    @Query("SELECT * FROM transactions WHERE date >= :startDate ORDER BY date DESC")
    fun getTransactionsSince(startDate: Long): Flow<List<TransactionEntity>>

    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE type = 'DEBIT' GROUP BY category")
    fun getCategoryTotals(): Flow<List<CategoryTotal>>
}

data class CategoryTotal(val category: String, val total: Double)

@Dao
interface SmsNotificationDao {

    @Query("SELECT * FROM sms_notifications ORDER BY receivedAt DESC")
    fun getAllSmsNotifications(): Flow<List<SmsNotificationEntity>>

    @Query("SELECT * FROM sms_notifications WHERE status = 'PENDING' ORDER BY receivedAt DESC")
    fun getPendingNotifications(): Flow<List<SmsNotificationEntity>>

    @Query("SELECT COUNT(*) FROM sms_notifications WHERE status = 'PENDING'")
    fun getPendingNotificationCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSmsNotification(notification: SmsNotificationEntity): Long

    @Query("UPDATE sms_notifications SET status = :status, transactionId = :transactionId WHERE id = :id")
    suspend fun updateNotificationStatus(id: Long, status: NotificationStatus, transactionId: Long?)

    @Query("SELECT * FROM sms_notifications WHERE id = :id")
    suspend fun getSmsNotificationById(id: Long): SmsNotificationEntity?

    @Query("SELECT COUNT(*) FROM sms_notifications WHERE smsBody = :smsBody")
    suspend fun countBySmsBody(smsBody: String): Int
}
