package com.expensetracker.di

import android.content.Context
import androidx.room.Room
import com.expensetracker.data.local.dao.SmsNotificationDao
import com.expensetracker.data.local.dao.TransactionDao
import com.expensetracker.data.local.database.ExpenseDatabase
import com.expensetracker.data.repository.SmsNotificationRepositoryImpl
import com.expensetracker.data.repository.TransactionRepositoryImpl
import com.expensetracker.domain.repository.SmsNotificationRepository
import com.expensetracker.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ExpenseDatabase {
        return Room.databaseBuilder(
            context,
            ExpenseDatabase::class.java,
            "expense_tracker.db"
        ).build()
    }

    @Provides
    fun provideTransactionDao(db: ExpenseDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideSmsNotificationDao(db: ExpenseDatabase): SmsNotificationDao = db.smsNotificationDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindSmsNotificationRepository(
        impl: SmsNotificationRepositoryImpl
    ): SmsNotificationRepository
}
