package com.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.expensetracker.data.local.converter.Converters
import java.time.LocalDateTime

@Entity(tableName = "sms_notifications")
@TypeConverters(Converters::class)
data class SmsNotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val rawMessage: String,
    val parsedAmount: Double,
    val parsedMerchant: String,
    val parsedCategory: String,
    val suggestedType: String,
    val receivedAt: LocalDateTime,
    val bankName: String,
    val isDismissed: Boolean = false
)