package com.team.emergencydirection.domain.usecase

import com.team.emergencydirection.model.User
import com.team.emergencydirection.repository.AuthRepository

class SignInWithEmailUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        return authRepository.signInWithEmailAndPassword(email, password)
    }
}
