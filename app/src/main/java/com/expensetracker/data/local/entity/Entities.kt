package com.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.expensetracker.domain.model.NotificationStatus
import com.expensetracker.domain.model.TransactionType
import java.util.Date

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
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

@Entity(tableName = "sms_notifications")
data class SmsNotificationEntity(
    @PrimaryKey(autoGenerate = true)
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
