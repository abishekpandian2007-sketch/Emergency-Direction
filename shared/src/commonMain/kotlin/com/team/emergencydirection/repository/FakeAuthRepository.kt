package com.team.emergencydirection.repository

import com.team.emergencydirection.model.AuthState
import com.team.emergencydirection.model.User
import com.team.emergencydirection.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAuthRepository : AuthRepository {

    // Pre-configured sample users with roles assigned by Admin in Firestore database
    private val sampleStudent = User(
        uid = "stu-101",
        email = "asha.student@school.edu",
        name = "Asha Sharma",
        role = UserRole.STUDENT,
        schoolId = "school-springfield-01",
        classId = "class-10a",
        assignedAssemblyPointId = "point-north-ground"
    )

    private val sampleTeacher = User(
        uid = "tch-202",
        email = "raj.teacher@school.edu",
        name = "Mr. Raj Kumar",
        role = UserRole.TEACHER,
        schoolId = "school-springfield-01",
        classId = "class-10a",
        assignedAssemblyPointId = "point-north-ground"
    )

    private val sampleAdmin = User(
        uid = "adm-303",
        email = "admin@school.edu",
        name = "Principal Roy",
        role = UserRole.ADMIN,
        schoolId = "school-springfield-01",
        assignedAssemblyPointId = "point-main-gate"
    )

    private val _authState = MutableStateFlow(
        AuthState(
            currentUser = sampleStudent,
            isLoading = false,
            errorMessage = null,
            isDemoMode = true
        )
    )
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    override suspend fun signInWithEmailAndPassword(email: String, password: String): Result<User> {
        _authState.value = _authState.value.copy(isLoading = true, errorMessage = null)

        if (password.length < 4) {
            _authState.value = _authState.value.copy(
                isLoading = false,
                errorMessage = "Invalid credentials. Password must be at least 4 characters."
            )
            return Result.failure(IllegalArgumentException("Invalid credentials"))
        }

        val user = when {
            email.contains("admin", ignoreCase = true) -> sampleAdmin
            email.contains("teacher", ignoreCase = true) -> sampleTeacher
            else -> sampleStudent
        }

        _authState.value = _authState.value.copy(
            currentUser = user,
            isLoading = false,
            errorMessage = null
        )
        return Result.success(user)
    }

    override suspend fun signOut() {
        _authState.value = _authState.value.copy(currentUser = null, errorMessage = null)
    }

    override fun switchDemoRole(role: UserRole) {
        if (!_authState.value.isDemoMode) return // Disabled in production/live mode

        val targetUser = when (role) {
            UserRole.STUDENT -> sampleStudent
            UserRole.TEACHER -> sampleTeacher
            UserRole.ADMIN -> sampleAdmin
        }
        _authState.value = _authState.value.copy(currentUser = targetUser)
    }

    override fun toggleDemoMode(enabled: Boolean) {
        _authState.value = _authState.value.copy(
            isDemoMode = enabled,
            currentUser = if (enabled && _authState.value.currentUser == null) sampleStudent else _authState.value.currentUser
        )
    }
}
