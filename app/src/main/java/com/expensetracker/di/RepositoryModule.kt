package com.expensetracker.di

import com.expensetracker.data.repository.AuthRepositoryImpl
import com.expensetracker.data.repository.SavingsGoalRepositoryImpl
import com.expensetracker.data.repository.SmsNotificationRepositoryImpl
import com.expensetracker.data.repository.SpendingChallengeRepositoryImpl
import com.expensetracker.data.repository.TransactionRepositoryImpl
import com.expensetracker.data.repository.UserProfileRepositoryImpl
import com.expensetracker.domain.repository.AuthRepository
import com.expensetracker.domain.repository.SavingsGoalRepository
import com.expensetracker.domain.repository.SmsNotificationRepository
import com.expensetracker.domain.repository.SpendingChallengeRepository
import com.expensetracker.domain.repository.TransactionRepository
import com.expensetracker.domain.repository.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(impl: TransactionRepositoryImpl): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindSavingsGoalRepository(impl: SavingsGoalRepositoryImpl): SavingsGoalRepository

    @Binds
    @Singleton
    abstract fun bindChallengeRepository(impl: SpendingChallengeRepositoryImpl): SpendingChallengeRepository

    @Binds
    @Singleton
    abstract fun bindSmsNotificationRepository(impl: SmsNotificationRepositoryImpl): SmsNotificationRepository

    @Binds @Singleton
    abstract fun bindUserProfileRepository(impl: UserProfileRepositoryImpl): UserProfileRepository
}