package com.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.expensetracker.data.local.entity.SmsNotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SmsNotificationDao {

    @Query("SELECT * FROM sms_notifications WHERE userId = :userId AND isDismissed = 0 ORDER BY receivedAt DESC")
    fun observePending(userId: String): Flow<List<SmsNotificationEntity>>

    @Query("SELECT * FROM sms_notifications WHERE id = :id")
    suspend fun getById(id: String): SmsNotificationEntity?

    @Query("SELECT COUNT(*) FROM sms_notifications WHERE userId = :userId AND isDismissed = 0")
    fun observePendingCount(userId: String): Flow<Int>

    @Upsert
    suspend fun upsert(entity: SmsNotificationEntity)

    @Query("UPDATE sms_notifications SET isDismissed = 1 WHERE id = :id")
    suspend fun dismiss(id: String)

    @Query("UPDATE sms_notifications SET isDismissed = 1 WHERE userId = :userId")
    suspend fun dismissAll(userId: String)

    @Query("DELETE FROM sms_notifications WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}