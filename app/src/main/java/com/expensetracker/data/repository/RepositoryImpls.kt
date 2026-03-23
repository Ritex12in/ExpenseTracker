package com.expensetracker.data.repository

import com.expensetracker.data.local.dao.SmsNotificationDao
import com.expensetracker.data.local.dao.TransactionDao
import com.expensetracker.data.local.entity.SmsNotificationEntity
import com.expensetracker.data.local.entity.TransactionEntity
import com.expensetracker.domain.model.NotificationStatus
import com.expensetracker.domain.model.SmsNotification
import com.expensetracker.domain.model.Transaction
import com.expensetracker.domain.repository.SmsNotificationRepository
import com.expensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override fun getAllTransactions(): Flow<List<Transaction>> =
        transactionDao.getAllTransactions().map { entities -> entities.map { it.toDomain() } }

    override fun getRecentTransactions(limit: Int): Flow<List<Transaction>> =
        transactionDao.getRecentTransactions(limit).map { entities -> entities.map { it.toDomain() } }

    override suspend fun insertTransaction(transaction: Transaction): Long =
        transactionDao.insertTransaction(transaction.toEntity())

    override suspend fun deleteTransaction(id: Long) = transactionDao.deleteTransaction(id)

    override suspend fun getTransactionById(id: Long): Transaction? =
        transactionDao.getTransactionById(id)?.toDomain()

    override fun getTotalIncome(): Flow<Double> = transactionDao.getTotalIncome()

    override fun getTotalExpense(): Flow<Double> = transactionDao.getTotalExpense()

    override fun getTransactionsByCategory(): Flow<Map<String, Double>> =
        transactionDao.getCategoryTotals().map { list -> list.associate { it.category to it.total } }

    override fun getMonthlyTransactions(): Flow<List<Transaction>> =
        transactionDao.getAllTransactions().map { entities -> entities.map { it.toDomain() } }

    private fun TransactionEntity.toDomain() = Transaction(
        id = id, amount = amount, type = type, description = description,
        category = category, date = date, bankName = bankName,
        smsId = smsId, isFromSms = isFromSms
    )

    private fun Transaction.toEntity() = TransactionEntity(
        id = id, amount = amount, type = type, description = description,
        category = category, date = date, bankName = bankName,
        smsId = smsId, isFromSms = isFromSms
    )
}

@Singleton
class SmsNotificationRepositoryImpl @Inject constructor(
    private val smsNotificationDao: SmsNotificationDao
) : SmsNotificationRepository {

    override fun getAllSmsNotifications(): Flow<List<SmsNotification>> =
        smsNotificationDao.getAllSmsNotifications().map { it.map { e -> e.toDomain() } }

    override fun getPendingNotifications(): Flow<List<SmsNotification>> =
        smsNotificationDao.getPendingNotifications().map { it.map { e -> e.toDomain() } }

    override fun getPendingNotificationCount(): Flow<Int> =
        smsNotificationDao.getPendingNotificationCount()

    override suspend fun insertSmsNotification(notification: SmsNotification): Long =
        smsNotificationDao.insertSmsNotification(notification.toEntity())

    override suspend fun updateNotificationStatus(
        id: Long, status: NotificationStatus, transactionId: Long?
    ) = smsNotificationDao.updateNotificationStatus(id, status, transactionId)

    override suspend fun getSmsNotificationById(id: Long): SmsNotification? =
        smsNotificationDao.getSmsNotificationById(id)?.toDomain()

    override suspend fun isSmsAlreadyProcessed(smsBody: String): Boolean =
        smsNotificationDao.countBySmsBody(smsBody) > 0

    private fun SmsNotificationEntity.toDomain() = SmsNotification(
        id = id, smsBody = smsBody, parsedAmount = parsedAmount, parsedType = parsedType,
        parsedDescription = parsedDescription, parsedBankName = parsedBankName,
        receivedAt = receivedAt, status = status, transactionId = transactionId
    )

    private fun SmsNotification.toEntity() = SmsNotificationEntity(
        id = id, smsBody = smsBody, parsedAmount = parsedAmount, parsedType = parsedType,
        parsedDescription = parsedDescription, parsedBankName = parsedBankName,
        receivedAt = receivedAt, status = status, transactionId = transactionId
    )
}
