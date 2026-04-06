package com.expensetracker.domain.repository

import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    fun observe(userId: String): Flow<UserProfile?>
    suspend fun get(userId: String): UserProfile?
    suspend fun save(profile: UserProfile): AppResult<Unit>
    fun startListening(userId: String)
    fun stopListening()
}