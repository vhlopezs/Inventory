package com.example.inventory.login.domain.usecase

import com.example.inventory.login.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveAuthStateUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Flow<Boolean> {
        return repository.isUserLoggedIn
    }
}