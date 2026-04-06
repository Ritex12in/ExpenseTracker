package com.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.expensetracker.data.local.converter.Converters
import java.time.LocalDateTime

@Entity(tableName = "transactions")
@TypeConverters(Converters::class)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val amount: Double,
    val type: String,                  // "INCOME" | "EXPENSE"
    val category: String,              // Category enum name
    val title: String,
    val note: String,
    val date: LocalDateTime,
    val isFromSms: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)