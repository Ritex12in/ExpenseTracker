package com.expensetracker.data.repository

import com.expensetracker.data.local.dao.UserProfileDao
import com.expensetracker.data.mapper.toDomain
import com.expensetracker.data.mapper.toFirestoreMap
import com.expensetracker.data.mapper.toUserProfileEntity
import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.UserProfile
import com.expensetracker.domain.repository.UserProfileRepository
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
class UserProfileRepositoryImpl @Inject constructor(
    private val dao: UserProfileDao,
    private val firestore: FirebaseFirestore
) : UserProfileRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var listener: ListenerRegistration? = null

    // Profile document path: users/{userId}/profile/data
    private fun doc(userId: String) =
        firestore.collection("users").document(userId)
            .collection("profile").document("data")

    override fun observe(userId: String): Flow<UserProfile?> =
        dao.observe(userId).map { it?.toDomain() }

    override suspend fun get(userId: String): UserProfile? = dao.get(userId)?.toDomain()

    override suspend fun save(profile: UserProfile): AppResult<Unit> = try {
        doc(profile.userId).set(profile.toFirestoreMap()).await()
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(e.localizedMessage ?: "Save failed", e)
    }

    override fun startListening(userId: String) {
        stopListening()
        listener = doc(userId).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
            scope.launch {
                snapshot.data?.toUserProfileEntity(userId)?.let { dao.upsert(it) }
            }
        }
    }

    override fun stopListening() {
        listener?.remove(); listener = null
    }
}