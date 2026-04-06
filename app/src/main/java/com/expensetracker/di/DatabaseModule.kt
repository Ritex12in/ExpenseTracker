package com.expensetracker.di

import android.content.Context
import androidx.room.Room
import com.expensetracker.data.local.dao.SavingsGoalDao
import com.expensetracker.data.local.dao.SmsNotificationDao
import com.expensetracker.data.local.dao.SpendingChallengeDao
import com.expensetracker.data.local.dao.TransactionDao
import com.expensetracker.data.local.dao.UserProfileDao
import com.expensetracker.data.local.database.ExpenseTrackerDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.jvm.java

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ExpenseTrackerDatabase =
        Room.databaseBuilder(context, ExpenseTrackerDatabase::class.java, "spendsense.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideTransactionDao(db: ExpenseTrackerDatabase): TransactionDao = db.transactionDao()
    @Provides fun provideSavingsGoalDao(db: ExpenseTrackerDatabase): SavingsGoalDao = db.savingsGoalDao()
    @Provides fun provideChallengeDao(db: ExpenseTrackerDatabase): SpendingChallengeDao = db.spendingChallengeDao()
    @Provides fun provideSmsDao(db: ExpenseTrackerDatabase): SmsNotificationDao = db.smsNotificationDao()
    @Provides fun provideProfileDao(db: ExpenseTrackerDatabase): UserProfileDao = db.userProfileDao()
}