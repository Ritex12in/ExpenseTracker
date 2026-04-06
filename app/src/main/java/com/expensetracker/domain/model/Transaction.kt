package com.expensetracker.domain.model

import java.time.LocalDateTime

data class Transaction(
    val id: String,
    val userId: String,
    val amount: Double,
    val type: TransactionType,
    val category: Category,
    val title: String,
    val note: String,
    val date: LocalDateTime,
    val isFromSms: Boolean = false
)