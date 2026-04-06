package com.expensetracker.data.repository

import com.expensetracker.data.local.dao.SmsNotificationDao
import com.expensetracker.data.mapper.toDomain
import com.expensetracker.data.mapper.toEntity
import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.SmsNotification
import com.expensetracker.domain.repository.SmsNotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsNotificationRepositoryImpl @Inject constructor(
    private val dao: SmsNotificationDao
) : SmsNotificationRepository {

    override fun observePending(userId: String): Flow<List<SmsNotification>> =
        dao.observePending(userId).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): SmsNotification? {
        return dao.getById(id)?.toDomain()
    }

    override fun observePendingCount(userId: String): Flow<Int> =
        dao.observePendingCount(userId)

    override suspend fun save(notification: SmsNotification): AppResult<Unit> = try {
        dao.upsert(notification.toEntity())
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(e.localizedMessage ?: "Save failed", e)
    }

    override suspend fun dismiss(id: String): AppResult<Unit> = try {
        dao.dismiss(id)
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(e.localizedMessage ?: "Dismiss failed", e)
    }

    override suspend fun dismissAll(userId: String): AppResult<Unit> = try {
        dao.dismissAll(userId)
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(e.localizedMessage ?: "Dismiss all failed", e)
    }
}