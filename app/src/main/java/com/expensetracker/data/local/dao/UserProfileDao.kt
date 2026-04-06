package com.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.expensetracker.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {

    @Query("SELECT * FROM user_profile WHERE userId = :userId")
    fun observe(userId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE userId = :userId")
    suspend fun get(userId: String): UserProfileEntity?

    @Upsert
    suspend fun upsert(entity: UserProfileEntity)


    @Query("DELETE FROM user_profile WHERE userId = :userId")
    suspend fun deleteForUser(userId: String)
}