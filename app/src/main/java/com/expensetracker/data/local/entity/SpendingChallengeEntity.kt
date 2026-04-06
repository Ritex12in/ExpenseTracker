package com.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.expensetracker.data.local.converter.Converters
import java.time.LocalDate

@Entity(tableName = "spending_challenges")
@TypeConverters(Converters::class)
data class SpendingChallengeEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val limitAmount: Double,
    val spentAmount: Double,
    val category: String?,             // nullable — null means all-category challenge
    val startDate: LocalDate,
    val endDate: LocalDate,
    val streakDays: Int,
    val isActive: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)