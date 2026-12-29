package com.team.emergencydirection.domain.usecase

import com.team.emergencydirection.model.User
import com.team.emergencydirection.repository.AuthRepository

class SignInWithGoogleUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(idToken: String, email: String? = null): Result<User> {
        return authRepository.signInWithGoogle(idToken, email)
    }
}
