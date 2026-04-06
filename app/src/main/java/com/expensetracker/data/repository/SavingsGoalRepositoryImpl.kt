package com.expensetracker.data.repository

import com.expensetracker.data.local.dao.SavingsGoalDao
import com.expensetracker.data.mapper.toDomain
import com.expensetracker.data.mapper.toFirestoreMap
import com.expensetracker.data.mapper.toSavingsGoalEntity
import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.SavingsGoal
import com.expensetracker.domain.repository.SavingsGoalRepository
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavingsGoalRepositoryImpl @Inject constructor(
    private val dao: SavingsGoalDao,
    private val firestore: FirebaseFirestore
) : SavingsGoalRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var listener: ListenerRegistration? = null

    private fun col(userId: String) =
        firestore.collection("users").document(userId).collection("goals")

    override fun observeAll(userId: String): Flow<List<SavingsGoal>> =
        dao.observeAll(userId).map { it.map { e -> e.toDomain() } }

    override suspend fun getById(id: String): SavingsGoal? = dao.getById(id)?.toDomain()

    override suspend fun save(goal: SavingsGoal): AppResult<Unit> = try {
        col(goal.userId).document(goal.id).set(goal.toFirestoreMap()).await()
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(e.localizedMessage ?: "Save failed", e)
    }

    override suspend fun delete(id: String, userId: String): AppResult<Unit> = try {
        col(userId).document(id).delete().await()
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(e.localizedMessage ?: "Delete failed", e)
    }

    override fun startListening(userId: String) {
        stopListening()
        listener = col(userId).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            scope.launch {
                snapshot.documentChanges.forEach { change ->
                    when (change.type) {
                        DocumentChange.Type.ADDED,
                        DocumentChange.Type.MODIFIED ->
                            change.document.data.toSavingsGoalEntity(userId).let { dao.upsert(it) }

                        DocumentChange.Type.REMOVED ->
                            dao.delete(change.document.id)
                    }
                }
            }
        }
    }

    override fun stopListening() {
        listener?.remove(); listener = null
    }
}