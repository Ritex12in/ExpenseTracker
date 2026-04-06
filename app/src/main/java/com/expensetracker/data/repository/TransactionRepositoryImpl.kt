package com.expensetracker.data.repository

import com.expensetracker.data.local.dao.TransactionDao
import com.expensetracker.data.mapper.toDomain
import com.expensetracker.data.mapper.toFirestoreMap
import com.expensetracker.data.mapper.toTransactionEntity
import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.Transaction
import com.expensetracker.domain.repository.TransactionRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao,
    private val firestore: FirebaseFirestore
) : TransactionRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var listener: ListenerRegistration? = null

    private fun col(userId: String) =
        firestore.collection("users").document(userId).collection("transactions")

    override fun observeAll(userId: String): Flow<List<Transaction>> =
        dao.observeAll(userId).map { it.map { e -> e.toDomain() } }

    override fun observeByDateRange(
        userId: String,
        from: LocalDate,
        to: LocalDate
    ): Flow<List<Transaction>> =
        dao.observeByDateRange(
            userId,
            from.atStartOfDay().toString(),
            to.plusDays(1).atStartOfDay().toString()
        ).map { it.map { e -> e.toDomain() } }

    override fun search(userId: String, query: String): Flow<List<Transaction>> =
        dao.search(userId, query).map { it.map { e -> e.toDomain() } }

    override suspend fun getById(id: String): Transaction? = dao.getById(id)?.toDomain()

    override suspend fun getTotalIncome(userId: String, from: LocalDate, to: LocalDate): Double =
        dao.getTotalIncome(
            userId,
            from.atStartOfDay().toString(),
            to.plusDays(1).atStartOfDay().toString()
        ) ?: 0.0

    override suspend fun getTotalExpense(userId: String, from: LocalDate, to: LocalDate): Double =
        dao.getTotalExpense(
            userId,
            from.atStartOfDay().toString(),
            to.plusDays(1).atStartOfDay().toString()
        ) ?: 0.0

    override suspend fun save(transaction: Transaction): AppResult<Unit> = try {
        col(transaction.userId).document(transaction.id)
            .set(transaction.toFirestoreMap()).await()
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
                        com.google.firebase.firestore.DocumentChange.Type.ADDED,
                        com.google.firebase.firestore.DocumentChange.Type.MODIFIED -> {
                            change.document.data
                                .toTransactionEntity(userId)
                                .let { dao.upsert(it) }
                        }

                        com.google.firebase.firestore.DocumentChange.Type.REMOVED -> {
                            dao.delete(change.document.id)
                        }
                    }
                }
            }
        }
    }

    override fun stopListening() {
        listener?.remove()
        listener = null
    }
}