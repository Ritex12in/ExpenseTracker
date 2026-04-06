package com.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.expensetracker.data.local.converter.Converters
import java.time.LocalDate

@Entity(tableName = "savings_goals")
@TypeConverters(Converters::class)
data class SavingsGoalEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val targetAmount: Double,
    val savedAmount: Double,
    val deadline: LocalDate?,
    val iconRes: String,               // drawable name string, e.g. "ic_goal_laptop"
    val colorHex: String,              // e.g. "#00C896"
    val updatedAt: Long = System.currentTimeMillis()
)