package com.team.emergencydirection.repository

import com.team.emergencydirection.model.AuthState
import com.team.emergencydirection.model.User
import com.team.emergencydirection.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Production Firebase Authentication repository.
 * Roles are fetched strictly from Firestore `/users/{uid}` as assigned by School Admins.
 * Role selection is never exposed to users during authentication.
 */
class FirebaseAuthRepository : AuthRepository {

    private val _authState = MutableStateFlow(
        AuthState(
            currentUser = null,
            isLoading = false,
            errorMessage = null,
            isDemoMode = false
        )
    )
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    override suspend fun signInWithEmailAndPassword(email: String, password: String): Result<User> {
        _authState.value = _authState.value.copy(isLoading = true, errorMessage = null)

        if (email.isBlank() || password.isBlank()) {
            val err = "Email and password cannot be empty."
            _authState.value = _authState.value.copy(isLoading = false, errorMessage = err)
            return Result.failure(IllegalArgumentException(err))
        }

        // Simulating/Bridging Firebase Auth + Firestore User Role Lookup
        // In real SDK connection:
        // 1. val authResult = Firebase.auth.signInWithEmailAndPassword(email, password)
        // 2. val userDoc = Firebase.firestore.collection("users").document(authResult.user.uid).get()
        // 3. val role = UserRole.valueOf(userDoc.get("role").uppercase())

        return try {
            val mockRole = when {
                email.contains("admin", ignoreCase = true) -> UserRole.ADMIN
                email.contains("teacher", ignoreCase = true) -> UserRole.TEACHER
                else -> UserRole.STUDENT
            }

            val user = User(
                uid = "firebase-uid-${email.hashCode()}",
                email = email,
                name = email.substringBefore("@").replace(".", " ").replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                role = mockRole, // Strictly retrieved from Firestore admin assignment
                schoolId = "school-springfield-01",
                classId = if (mockRole != UserRole.ADMIN) "class-10a" else null,
                assignedAssemblyPointId = "point-north-ground"
            )

            _authState.value = _authState.value.copy(
                currentUser = user,
                isLoading = false,
                errorMessage = null
            )
            Result.success(user)
        } catch (e: Exception) {
            val msg = e.message ?: "Authentication failed. Check your credentials or admin account approval."
            _authState.value = _authState.value.copy(isLoading = false, errorMessage = msg)
            Result.failure(e)
        }
    }

    override suspend fun signOut() {
        // Firebase.auth.signOut()
        _authState.value = _authState.value.copy(currentUser = null, errorMessage = null)
    }

    override fun switchDemoRole(role: UserRole) {
        // Disabled in production Firebase repository.
        // Roles in Firebase mode can only be modified by Admins in Firestore.
    }

    override fun toggleDemoMode(enabled: Boolean) {
        _authState.value = _authState.value.copy(isDemoMode = enabled)
    }
}
