package com.expensetracker.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.expensetracker.data.local.converter.Converters
import com.expensetracker.data.local.dao.SavingsGoalDao
import com.expensetracker.data.local.dao.SmsNotificationDao
import com.expensetracker.data.local.dao.SpendingChallengeDao
import com.expensetracker.data.local.dao.TransactionDao
import com.expensetracker.data.local.dao.UserProfileDao
import com.expensetracker.data.local.entity.SavingsGoalEntity
import com.expensetracker.data.local.entity.SmsNotificationEntity
import com.expensetracker.data.local.entity.SpendingChallengeEntity
import com.expensetracker.data.local.entity.TransactionEntity
import com.expensetracker.data.local.entity.UserProfileEntity

@Database(
    entities = [
        TransactionEntity::class,
        SavingsGoalEntity::class,
        SpendingChallengeEntity::class,
        SmsNotificationEntity::class,
        UserProfileEntity::class,
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ExpenseTrackerDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun spendingChallengeDao(): SpendingChallengeDao
    abstract fun smsNotificationDao(): SmsNotificationDao
    abstract fun userProfileDao(): UserProfileDao
}