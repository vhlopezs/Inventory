package com.example.inventory.login.domain.repository

import com.example.inventory.login.domain.model.AuthSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val isUserLoggedIn: Flow<Boolean>

    suspend fun login(email: String, password: String): Result<Unit>

    suspend fun singUp(email: String, password: String): Result<Unit>

    suspend fun logout(): Result<Unit>

    fun getCurrentUser(): AuthSession?
}