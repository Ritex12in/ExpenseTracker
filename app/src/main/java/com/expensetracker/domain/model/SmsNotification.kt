package com.expensetracker.domain.model

import java.time.LocalDateTime

data class SmsNotification(
    val id: String,
    val userId: String,
    val rawMessage: String,
    val parsedAmount: Double,
    val parsedMerchant: String,
    val parsedCategory: Category,
    val suggestedType: TransactionType,
    val receivedAt: LocalDateTime,
    val bankName: String
)