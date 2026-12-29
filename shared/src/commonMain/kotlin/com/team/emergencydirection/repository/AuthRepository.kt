package com.team.emergencydirection.repository

import com.team.emergencydirection.model.AuthState
import com.team.emergencydirection.model.User
import com.team.emergencydirection.model.UserRole
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val authState: StateFlow<AuthState>

    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<User>
    suspend fun signOut()

    // Controlled demo/sample state switching (strictly available when isDemoMode = true)
    fun switchDemoRole(role: UserRole)
    fun toggleDemoMode(enabled: Boolean)
}
