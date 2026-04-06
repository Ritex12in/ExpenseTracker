package com.expensetracker.data.mapper

import com.expensetracker.data.local.entity.SmsNotificationEntity
import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.SmsNotification
import com.expensetracker.domain.model.Transaction
import com.expensetracker.domain.model.TransactionType

fun SmsNotificationEntity.toDomain() = SmsNotification(
    id = id,
    userId = userId,
    rawMessage = rawMessage,
    parsedAmount = parsedAmount,
    parsedMerchant = parsedMerchant,
    parsedCategory = Category.fromName(parsedCategory),
    suggestedType = TransactionType.valueOf(suggestedType),
    receivedAt = receivedAt,
    bankName = bankName
)

fun SmsNotification.toEntity() = SmsNotificationEntity(
    id = id,
    userId = userId,
    rawMessage = rawMessage,
    parsedAmount = parsedAmount,
    parsedMerchant = parsedMerchant,
    parsedCategory = parsedCategory.name,
    suggestedType = suggestedType.name,
    receivedAt = receivedAt,
    bankName = bankName
)

fun SmsNotification.toTransaction() = Transaction(
    id = id,
    userId = userId,
    amount = parsedAmount,
    type = suggestedType,
    category = parsedCategory,
    title = parsedMerchant,
    note = rawMessage,
    date = receivedAt,
    isFromSms = true,
)