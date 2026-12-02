package com.example.inventory.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: NavRoutes,
    val label: String,
    val icon: ImageVector
) {
    data object Inventory : BottomNavItem(
        route = NavRoutes.Home,
        label = "Inventario",
        icon = Icons.Default.Home
    )

    data object Account : BottomNavItem(
        route = NavRoutes.Account,
        label = "Cuenta",
        icon = Icons.Default.Person
    )

    companion object {
        val items = listOf(Inventory, Account)
    }
}