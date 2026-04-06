package com.expensetracker.domain.repository

import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.SmsNotification
import kotlinx.coroutines.flow.Flow

interface SmsNotificationRepository {
    fun observePending(userId: String): Flow<List<SmsNotification>>
    suspend fun getById(id: String): SmsNotification?
    fun observePendingCount(userId: String): Flow<Int>
    suspend fun save(notification: SmsNotification): AppResult<Unit>
    suspend fun dismiss(id: String): AppResult<Unit>
    suspend fun dismissAll(userId: String): AppResult<Unit>
}