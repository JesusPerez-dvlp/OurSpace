package com.example.ourspace.data.repository

import com.example.ourspace.data.model.UserRole
import com.example.ourspace.data.model.UserSession
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    companion object {
        private const val DAVID_EMAIL = "daviddegabriel91@gmail.com"
        private const val SAHO_EMAIL = "yaredvivian@gmail.com"
    }

    fun getCurrentSession(): UserSession? = auth.currentUser?.toUserSession()

    fun observeAuthState(): Flow<UserSession?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.toUserSession())
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signIn(email: String, password: String): Result<UserSession> = runCatching {
        val cleanEmail = email.trim()
        val authResult = auth.signInWithEmailAndPassword(cleanEmail, password).await()
        val user = authResult.user ?: throw IllegalStateException("No se pudo obtener la sesión del usuario.")
        val session = user.toUserSession()

        if (session.role == UserRole.UNAUTHORIZED) {
            auth.signOut()
            throw SecurityException("Esta cuenta no tiene acceso a Our Space.")
        }
        session
    }

    fun signOut() {
        auth.signOut()
    }

    private fun FirebaseUser.toUserSession(): UserSession {
        val userEmail = email.orEmpty().trim()
        val assignedRole = when {
            userEmail.equals(DAVID_EMAIL, ignoreCase = true) -> UserRole.DAVID
            userEmail.equals(SAHO_EMAIL, ignoreCase = true) -> UserRole.SAHO
            else -> UserRole.UNAUTHORIZED
        }
        return UserSession(
            uid = uid,
            email = userEmail,
            role = assignedRole
        )
    }
}