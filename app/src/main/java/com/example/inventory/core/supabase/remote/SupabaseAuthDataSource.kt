package com.example.inventory.core.supabase.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.flow.StateFlow

class SupabaseAuthDataSource(private val supabaseClient: SupabaseClient) {
    //Estado en tiempo de real de la sesion
    val sesionStatus: StateFlow<SessionStatus> = supabaseClient.auth.sessionStatus

    //Iniciar sesion con correo y contraseña
    suspend fun singInWithEmail(emailInput: String, passwordInput: String) {
        supabaseClient.auth.signInWith(Email) {
            email = emailInput
            password = passwordInput
        }
    }

    //Registrar un nuevo usuario
    suspend fun singUpWithEmail(emailInput: String, passwordInput: String) {
        supabaseClient.auth.signUpWith(Email) {
            email = emailInput
            password = passwordInput
        }
    }


    // Obtener los datos del usuario conectado actualmente
    fun getCurrentUser(): UserInfo? {
        return supabaseClient.auth.currentUserOrNull()
    }

    // Cerrar sesion
    suspend fun singOut(){
        supabaseClient.auth.signOut()
    }

}