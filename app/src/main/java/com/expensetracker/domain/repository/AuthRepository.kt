package com.expensetracker.domain.repository

import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: AuthUser?
    fun observeAuthState(): Flow<AuthUser?>
    suspend fun signInWithEmail(email: String, password: String): AppResult<AuthUser>
    suspend fun signUpWithEmail(email: String, password: String, name: String): AppResult<AuthUser>
    suspend fun signInWithGoogle(idToken: String): AppResult<AuthUser>
    suspend fun sendPasswordResetEmail(email: String): AppResult<Unit>
    suspend fun signOut()
    suspend fun deleteAccount(): AppResult<Unit>
}