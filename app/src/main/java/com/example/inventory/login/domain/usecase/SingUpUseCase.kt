package com.example.inventory.login.domain.usecase

import com.example.inventory.login.domain.repository.AuthRepository

class SingUpUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> {
        val cleanEmail = email.trim()

        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Ingresa un correo electronico válido"))
        }

        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres"))
        }

        return repository.singUp(cleanEmail, password)
    }
}