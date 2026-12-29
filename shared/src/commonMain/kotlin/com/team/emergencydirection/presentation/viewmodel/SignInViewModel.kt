package com.team.emergencydirection.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.team.emergencydirection.domain.usecase.SignInWithEmailUseCase
import com.team.emergencydirection.domain.usecase.SignInWithGoogleUseCase
import com.team.emergencydirection.model.AuthState
import com.team.emergencydirection.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Platform-Agnostic ViewModel for Authentication & Sign In workflow.
 */
class SignInViewModel(
    private val authRepository: AuthRepository,
    private val signInWithEmailUseCase: SignInWithEmailUseCase = SignInWithEmailUseCase(authRepository),
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase = SignInWithGoogleUseCase(authRepository)
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.authState

    fun signInWithEmail(email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = signInWithEmailUseCase(email, pass)
            if (result.isSuccess) {
                onSuccess()
            }
        }
    }

    fun signInWithGoogle(idToken: String, email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = signInWithGoogleUseCase(idToken, email)
            if (result.isSuccess) {
                onSuccess()
            }
        }
    }
}
