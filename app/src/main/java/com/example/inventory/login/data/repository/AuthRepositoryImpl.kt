package com.example.inventory.login.data.repository

import com.example.inventory.core.supabase.remote.SupabaseAuthDataSource
import com.example.inventory.login.domain.model.AuthSession
import com.example.inventory.login.domain.repository.AuthRepository
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapNotNull

class AuthRepositoryImpl(private val authDataSource: SupabaseAuthDataSource) : AuthRepository {

    override val isUserLoggedIn: Flow<Boolean> = authDataSource.sesionStatus
        .mapNotNull { status ->
            when (status) {
                is SessionStatus.Authenticated -> true
                is SessionStatus.NotAuthenticated -> false
                else -> null
            }
        }
        .distinctUntilChanged()

    override suspend fun login(
        email: String,
        password: String
    ): Result<Unit> {
        return try {
            authDataSource.singInWithEmail(email, password)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(mapAuthError(e))
        }
    }

    override suspend fun singUp(
        email: String,
        password: String
    ): Result<Unit> {
        return try {
            authDataSource.singUpWithEmail(email, password)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(mapAuthError(e))
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            authDataSource.singOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(mapAuthError(e))
        }
    }

    override fun getCurrentUser(): AuthSession? {
        val userInfo = authDataSource.getCurrentUser() ?: return null
        return AuthSession(
            id = userInfo.id,
            email = userInfo.email.orEmpty()
        )
    }

    private fun mapAuthError(e: Exception): Exception {
        val rawMessage = e.message.orEmpty()
        val friendlyMessage = when {
            rawMessage.contains("Invalid login credentials", ignoreCase = true) ->
                "Correo o contraseña incorrectos"
            rawMessage.contains("User already registered", ignoreCase = true) ->
                "Este correo ya está registrado"
            rawMessage.contains("Email not confirmed", ignoreCase = true) ->
                "Debes confirmar tu correo antes de iniciar sesión"
            rawMessage.contains("Unable to resolve host", ignoreCase = true) ||
                    rawMessage.contains("timeout", ignoreCase = true) ->
                "Sin conexión a internet. Verifica tu red"
            else ->
                "Error de autenticación: ${rawMessage.substringBefore("\n")}"
        }
        return Exception(friendlyMessage)
    }
}