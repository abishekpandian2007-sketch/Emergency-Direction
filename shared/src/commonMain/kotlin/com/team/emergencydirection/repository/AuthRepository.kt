package com.team.emergencydirection.repository

import com.team.emergencydirection.model.AuthState
import com.team.emergencydirection.model.User
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val authState: StateFlow<AuthState>

    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<User>
    suspend fun signInWithGoogle(idToken: String, email: String? = null): Result<User>
    suspend fun signOut()
}
