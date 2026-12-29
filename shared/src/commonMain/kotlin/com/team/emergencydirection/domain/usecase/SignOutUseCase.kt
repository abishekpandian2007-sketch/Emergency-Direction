package com.team.emergencydirection.domain.usecase

import com.team.emergencydirection.repository.AuthRepository

class SignOutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke() {
        authRepository.signOut()
    }
}
