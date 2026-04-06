package com.expensetracker.domain.repository

import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface TransactionRepository {
    fun observeAll(userId: String): Flow<List<Transaction>>
    fun observeByDateRange(userId: String, from: LocalDate, to: LocalDate): Flow<List<Transaction>>
    fun search(userId: String, query: String): Flow<List<Transaction>>
    suspend fun getById(id: String): Transaction?
    suspend fun getTotalIncome(userId: String, from: LocalDate, to: LocalDate): Double
    suspend fun getTotalExpense(userId: String, from: LocalDate, to: LocalDate): Double
    suspend fun save(transaction: Transaction): AppResult<Unit>
    suspend fun delete(id: String, userId: String): AppResult<Unit>
    fun startListening(userId: String)
    fun stopListening()
}