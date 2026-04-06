package com.expensetracker.domain.repository

import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.SavingsGoal
import kotlinx.coroutines.flow.Flow

interface SavingsGoalRepository {
    fun observeAll(userId: String): Flow<List<SavingsGoal>>
    suspend fun getById(id: String): SavingsGoal?
    suspend fun save(goal: SavingsGoal): AppResult<Unit>
    suspend fun delete(id: String, userId: String): AppResult<Unit>
    fun startListening(userId: String)
    fun stopListening()
}