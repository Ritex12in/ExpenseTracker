package com.expensetracker.data.mapper

import com.expensetracker.data.local.entity.TransactionEntity
import com.expensetracker.domain.model.Category
import com.expensetracker.domain.model.Transaction
import com.expensetracker.domain.model.TransactionType

fun TransactionEntity.toDomain() = Transaction(
    id = id,
    userId = userId,
    amount = amount,
    type = TransactionType.valueOf(type),
    category = Category.fromName(category),
    title = title,
    note = note,
    date = date,
    isFromSms = isFromSms
)

fun Transaction.toEntity() = TransactionEntity(
    id = id,
    userId = userId,
    amount = amount,
    type = type.name,
    category = category.name,
    title = title,
    note = note,
    date = date,
    isFromSms = isFromSms,
    updatedAt = System.currentTimeMillis()
)

fun Transaction.toFirestoreMap() = mapOf(
    "id" to id,
    "userId" to userId,
    "amount" to amount,
    "type" to type.name,
    "category" to category.name,
    "title" to title,
    "note" to note,
    "date" to date.toString(),
    "isFromSms" to isFromSms,
    "updatedAt" to System.currentTimeMillis()
)

fun Map<String, Any?>.toTransactionEntity(userId: String) = TransactionEntity(
    id = this["id"] as? String ?: "",
    userId = userId,
    amount = (this["amount"] as? Number)?.toDouble() ?: 0.0,
    type = this["type"] as? String ?: "EXPENSE",
    category = this["category"] as? String ?: "OTHER",
    title = this["title"] as? String ?: "",
    note = this["note"] as? String ?: "",
    date = java.time.LocalDateTime.parse(
        this["date"] as? String ?: java.time.LocalDateTime.now().toString()
    ),
    isFromSms = this["isFromSms"] as? Boolean ?: false,
)