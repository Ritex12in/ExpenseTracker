package com.expensetracker.domain.repository

import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.SpendingChallenge
import kotlinx.coroutines.flow.Flow

interface SpendingChallengeRepository {
    fun observeAll(userId: String): Flow<List<SpendingChallenge>>
    suspend fun getById(id: String): SpendingChallenge?
    suspend fun save(challenge: SpendingChallenge): AppResult<Unit>
    suspend fun delete(id: String, userId: String): AppResult<Unit>
    fun startListening(userId: String)
    fun stopListening()
}