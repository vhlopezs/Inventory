package com.example.inventory.core.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.inventory.create.ui.CreateScreen
import com.example.inventory.detail.ui.DetailScreen
import com.example.inventory.edit.ui.EditScreen
import com.example.inventory.home.ui.HomeScreen

@Composable
fun AppNavHost() {

    val backStack = rememberNavBackStack(NavRoutes.Home)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<NavRoutes.Home> {
                HomeScreen(
                    navigateToCreateScreen = { backStack.add(NavRoutes.Create) },
                    navigateToDetailScreen = { productId ->
                        backStack.add(
                            NavRoutes.Detail(productId = productId)
                        )
                    }
                )
            }

            entry<NavRoutes.Create> {
                CreateScreen(
                    navigateToHome = { backStack.removeLastOrNull() }
                )
            }

            entry<NavRoutes.Detail> { key ->
                DetailScreen(
                    productId = key.productId,
                    navigateToEditScreen = { documentId ->
                        backStack.add(
                            NavRoutes.Edit(documentId)
                        )
                    },
                    navigateToHome = { backStack.removeLastOrNull() }
                )
            }

            entry<NavRoutes.Edit> { key ->
                EditScreen(
                    productId = key.productId,
                    navigateToDetail = { backStack.removeLastOrNull() }
                )
            }
        }
    )

}