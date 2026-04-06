package com.expensetracker.data.sync

import com.expensetracker.domain.repository.SavingsGoalRepository
import com.expensetracker.domain.repository.SpendingChallengeRepository
import com.expensetracker.domain.repository.TransactionRepository
import com.expensetracker.domain.repository.UserProfileRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataSyncManager @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val goalRepository: SavingsGoalRepository,
    private val challengeRepository: SpendingChallengeRepository,
    private val profileRepository: UserProfileRepository,
) {

    fun startAll(userId: String) {
        transactionRepository.startListening(userId)
        goalRepository.startListening(userId)
        challengeRepository.startListening(userId)
        profileRepository.startListening(userId)
    }

    fun stopAll() {
        transactionRepository.stopListening()
        goalRepository.stopListening()
        challengeRepository.stopListening()
        profileRepository.stopListening()
    }
}