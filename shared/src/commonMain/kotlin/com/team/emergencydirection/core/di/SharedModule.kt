package com.team.emergencydirection.core.di

import com.team.emergencydirection.domain.usecase.ResolveEvacuationStateUseCase
import com.team.emergencydirection.domain.usecase.SignInWithEmailUseCase
import com.team.emergencydirection.domain.usecase.SignInWithGoogleUseCase
import com.team.emergencydirection.domain.usecase.SignOutUseCase
import com.team.emergencydirection.presentation.viewmodel.SignInViewModel
import com.team.emergencydirection.repository.AuthRepository
import com.team.emergencydirection.repository.EmergencyRepository
import com.team.emergencydirection.repository.FirebaseAuthRepository
import com.team.emergencydirection.repository.FirebaseEmergencyRepository
import com.team.emergencydirection.repository.FirebaseRollCallRepository
import com.team.emergencydirection.repository.FirebaseSchoolRepository
import com.team.emergencydirection.repository.RollCallRepository
import com.team.emergencydirection.repository.SchoolRepository
import org.koin.dsl.module

val sharedModule = module {
    // Data Repositories
    single<AuthRepository> { FirebaseAuthRepository() }
    single<SchoolRepository> { FirebaseSchoolRepository() }
    single<EmergencyRepository> { FirebaseEmergencyRepository() }
    single<RollCallRepository> { FirebaseRollCallRepository() }

    // UseCases
    factory { ResolveEvacuationStateUseCase() }
    factory { SignInWithEmailUseCase(get()) }
    factory { SignInWithGoogleUseCase(get()) }
    factory { SignOutUseCase(get()) }

    // ViewModels
    factory { SignInViewModel(get(), get(), get()) }
}
