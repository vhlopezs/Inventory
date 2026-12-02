package com.example.inventory.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface NavRoutes : NavKey {
    @Serializable
    data object Home : NavRoutes

    @Serializable
    data object Create : NavRoutes

    @Serializable
    data object Login : NavRoutes

    @Serializable
    data object Splash : NavRoutes

    @Serializable
    data object Account : NavRoutes

    @Serializable
    data class Detail(val productId: Int) : NavRoutes

    @Serializable
    data class Edit(val productId: Int) : NavRoutes
}