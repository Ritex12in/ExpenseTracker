package com.expensetracker.domain.usecase

import com.expensetracker.data.mapper.toTransaction
import com.expensetracker.domain.repository.SmsNotificationRepository
import com.expensetracker.domain.repository.TransactionRepository
import javax.inject.Inject

class ProcessSmsNotificationUseCase @Inject constructor(
    private val smsNotificationRepository: SmsNotificationRepository,
    private val transactionRepository: TransactionRepository,
) {
    suspend fun dismissNotification(id: String) {
        smsNotificationRepository.dismiss(id)
    }

    suspend fun saveTransaction(smsId: String){
        val transaction = smsNotificationRepository.getById(smsId)?.toTransaction()
        if (transaction != null) {
            transactionRepository.save(transaction)
            smsNotificationRepository.dismiss(smsId)
        }
    }
}