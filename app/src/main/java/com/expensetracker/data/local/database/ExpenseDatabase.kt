package com.expensetracker.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.expensetracker.data.local.dao.SmsNotificationDao
import com.expensetracker.data.local.dao.TransactionDao
import com.expensetracker.data.local.entity.SmsNotificationEntity
import com.expensetracker.data.local.entity.TransactionEntity
import java.util.Date

@Database(
    entities = [TransactionEntity::class, SmsNotificationEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ExpenseDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun smsNotificationDao(): SmsNotificationDao
}

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time
}
