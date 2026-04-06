package com.expensetracker.data.repository

import com.expensetracker.domain.model.AppResult
import com.expensetracker.domain.model.AuthUser
import com.expensetracker.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth
) : AuthRepository {

    override val currentUser: AuthUser?
        get() = auth.currentUser?.let {
            AuthUser(it.uid, it.email, it.displayName, it.photoUrl?.toString())
        }

    override fun observeAuthState(): Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { fa ->
            trySend(fa.currentUser?.let {
                AuthUser(it.uid, it.email, it.displayName, it.photoUrl?.toString())
            })
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun signInWithEmail(email: String, password: String): AppResult<AuthUser> =
        try {
            val r = auth.signInWithEmailAndPassword(email, password).await()
            AppResult.Success(r.user!!.toAuthUser())
        } catch (e: Exception) {
            AppResult.Error(friendlyError(e), e)
        }

    override suspend fun signUpWithEmail(
        email: String,
        password: String,
        name: String
    ): AppResult<AuthUser> = try {
        val r = auth.createUserWithEmailAndPassword(email, password).await()
        val user = r.user!!
        user.updateProfile(
            com.google.firebase.auth.UserProfileChangeRequest.Builder()
                .setDisplayName(name).build()
        ).await()
        AppResult.Success(AuthUser(user.uid, user.email, name, null))
    } catch (e: Exception) {
        AppResult.Error(friendlyError(e), e)
    }

    override suspend fun signInWithGoogle(idToken: String): AppResult<AuthUser> = try {
        val r = auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
        AppResult.Success(r.user!!.toAuthUser())
    } catch (e: Exception) {
        AppResult.Error(friendlyError(e), e)
    }

    override suspend fun sendPasswordResetEmail(email: String): AppResult<Unit> = try {
        auth.sendPasswordResetEmail(email).await()
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(friendlyError(e), e)
    }

    override suspend fun signOut() = auth.signOut()

    override suspend fun deleteAccount(): AppResult<Unit> = try {
        auth.currentUser?.delete()?.await()
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(e.localizedMessage ?: "Delete failed", e)
    }

    private fun com.google.firebase.auth.FirebaseUser.toAuthUser() =
        AuthUser(uid, email, displayName, photoUrl?.toString())

    private fun friendlyError(e: Exception): String = when {
        e.message?.contains("already in use") == true -> "This email is already registered."
        e.message?.contains("password is invalid") == true ||
                e.message?.contains("no user record") == true -> "Incorrect email or password."

        e.message?.contains("badly formatted") == true -> "Enter a valid email address."
        e.message?.contains("network") == true -> "No internet connection."
        else -> e.localizedMessage ?: "Authentication failed."
    }
}