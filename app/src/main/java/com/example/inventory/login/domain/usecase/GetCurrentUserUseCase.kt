package com.example.inventory.login.domain.usecase

import com.example.inventory.login.domain.model.AuthSession
import com.example.inventory.login.domain.repository.AuthRepository

class GetCurrentUserUseCase(
    private val repository: AuthRepository
) {
    operator fun invoke(): AuthSession? = repository.getCurrentUser()
}