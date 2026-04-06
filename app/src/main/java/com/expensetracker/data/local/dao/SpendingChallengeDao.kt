package com.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.expensetracker.data.local.entity.SpendingChallengeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SpendingChallengeDao {

    @Query("SELECT * FROM spending_challenges WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeAll(userId: String): Flow<List<SpendingChallengeEntity>>

    @Query("SELECT * FROM spending_challenges WHERE id = :id")
    suspend fun getById(id: String): SpendingChallengeEntity?

    @Upsert
    suspend fun upsert(entity: SpendingChallengeEntity)

    @Upsert
    suspend fun upsertAll(entities: List<SpendingChallengeEntity>)

    @Query("DELETE FROM spending_challenges WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM spending_challenges WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}